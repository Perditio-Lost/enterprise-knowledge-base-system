-- ===============================================================
-- 先删除已存在的对象（表/类型/索引/触发器/函数）
-- ===============================================================

-- 删除触发器
DROP TRIGGER IF EXISTS trg_lines_nodeup_check ON lines;
DROP TRIGGER IF EXISTS trg_kb_after_insert_update ON knowledge_base;
DROP TRIGGER IF EXISTS trg_kb_content_after_insert_update ON knowledge_content;
DROP TRIGGER IF EXISTS trg_kb_content_after_delete ON knowledge_content;

-- 删除触发器函数
DROP FUNCTION IF EXISTS check_nodeup_is_tag() CASCADE;
DROP FUNCTION IF EXISTS trg_kb_after_change() CASCADE;
DROP FUNCTION IF EXISTS trg_kb_content_after_change() CASCADE;
DROP FUNCTION IF EXISTS refresh_kb_tsv(INTEGER) CASCADE;

-- 删除索引
DROP INDEX IF EXISTS idx_account_role;
DROP INDEX IF EXISTS uk_review_num;
DROP INDEX IF EXISTS idx_review_person;
DROP INDEX IF EXISTS idx_review_kb_id;
DROP INDEX IF EXISTS idx_knowledge_search_tsv;

-- 删除表（按外键依赖顺序）
DROP TABLE IF EXISTS lines CASCADE;
DROP TABLE IF EXISTS nodes CASCADE;
DROP TABLE IF EXISTS knowledge_search CASCADE;
DROP TABLE IF EXISTS knowledge_content CASCADE;
DROP TABLE IF EXISTS knowledge_base CASCADE;
DROP TABLE IF EXISTS review CASCADE;
DROP TABLE IF EXISTS account CASCADE;

-- 删除类型
DROP TYPE IF EXISTS enum_role;


-- ===============================================================
-- ENUM：账号角色类型（root = 超管、manager = 管理员、user = 普通用户）
-- ===============================================================
CREATE TYPE enum_role AS ENUM ('root', 'manager', 'user');


-- ===============================================================
-- 1. 账号表：account
-- ---------------------------------------------------------------
-- 用途：统一管理系统登录用户（管理员/普通用户）
-- ===============================================================
CREATE TABLE account (
    id          SERIAL PRIMARY KEY,                   -- 主键
    username    VARCHAR(50) NOT NULL UNIQUE,          -- 登录用户名（唯一）
    pwd_hash    CHAR(60)    NOT NULL,                 -- bcrypt 哈希值
    role        enum_role   NOT NULL,                 -- 用户角色（root/manager/user）
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()    -- 创建时间
);

-- 按角色查询的索引
CREATE INDEX IF NOT EXISTS idx_account_role ON account(role);


-- ===============================================================
-- 4.1 knowledge_base：知识库主表（元数据）
-- ---------------------------------------------------------------
-- 用途：存储文件名、关键字、上传者等轻量元信息
-- ===============================================================
CREATE TABLE knowledge_base (
    id              SERIAL PRIMARY KEY,                  -- 主键ID
    num             VARCHAR(32) NOT NULL UNIQUE,         -- 业务编号（如外部编号）
    title           TEXT NOT NULL,                       -- 标题（PDF文件名等）
    keywords        TEXT,                                -- 关键字（可为空）
    uploader        VARCHAR(50) REFERENCES account(username), -- 上传者用户名（可为空）
    uploaded_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),  -- 上传时间
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),  -- 更新时间（需要在应用层/触发器更新）
    views           INTEGER NOT NULL DEFAULT 0,          -- 浏览量
    favorites       INTEGER NOT NULL DEFAULT 0           -- 收藏量
);


-- ===============================================================
-- 4.2 knowledge_content：正文（大文本）
-- ---------------------------------------------------------------
-- 用途：存储大量正文内容，与 knowledge_base 一对一
-- ===============================================================
CREATE TABLE knowledge_content (
    kb_id    INTEGER PRIMARY KEY
             REFERENCES knowledge_base(id)
             ON DELETE CASCADE,
    content  TEXT NOT NULL
);


-- ===============================================================
-- 4.3 knowledge_search：全文检索向量（单独表）
-- ---------------------------------------------------------------
-- 用途：把标题/关键字/正文生成 tsvector，加速检索
-- ===============================================================
CREATE TABLE knowledge_search (
    kb_id  INTEGER PRIMARY KEY
           REFERENCES knowledge_base(id)
           ON DELETE CASCADE,
    tsv    tsvector                    -- 全文检索向量
);

-- GIN 索引用于全文搜索
CREATE INDEX IF NOT EXISTS idx_knowledge_search_tsv ON knowledge_search USING GIN(tsv);


-- ===============================================================
-- 3. 树结构：nodes / lines 表（Node/Line）
-- ---------------------------------------------------------------
-- 用途：树节点（Tag / Content / Folder 等）及父子关系
-- 说明：使用小写表名 nodes/lines，避免大小写/引号带来的混淆
-- ===============================================================
CREATE TABLE nodes (
    id   SERIAL PRIMARY KEY,   -- 节点 ID（用 id 替代 num，常规命名）
    text TEXT,                -- 节点文本
    type VARCHAR(50) NOT NULL -- 节点类型（'Tag'/'Content'/'Folder' 等）
);

CREATE TABLE lines (
    id        SERIAL PRIMARY KEY,
    nodeup    INTEGER NOT NULL,      -- 父节点（必须为 Tag 类型）
    nodedown  INTEGER NOT NULL,      -- 子节点（有效 node id）
    FOREIGN KEY (nodeup) REFERENCES nodes(id) ON DELETE CASCADE,
    FOREIGN KEY (nodedown) REFERENCES nodes(id) ON DELETE CASCADE
);

-- 检查 nodeup 是否为 Tag（触发器函数）
CREATE OR REPLACE FUNCTION check_nodeup_is_tag()
RETURNS TRIGGER AS $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM nodes n
        WHERE n.id = NEW.nodeup AND n.type = 'Tag'
    ) THEN
        RAISE EXCEPTION 'nodeup must reference a Node with type ''Tag''';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_lines_nodeup_check
BEFORE INSERT OR UPDATE ON lines
FOR EACH ROW EXECUTE FUNCTION check_nodeup_is_tag();

-- ===============================================================
-- 2. 评价记录表：review
-- ---------------------------------------------------------------
-- 用途：记录用户对知识库内容的评价
-- 说明：kb_id 改为 INTEGER，引用 knowledge_base(id)（一致且更可靠）
-- ===============================================================
CREATE TABLE review (
    id           SERIAL PRIMARY KEY,      -- 主键
    num          VARCHAR(32) NOT NULL,    -- 评价编号（业务唯一编号）
    person       VARCHAR(50) NOT NULL,    -- 评价人
    review_date  DATE        NOT NULL,    -- 评价日期
    context      TEXT,                    -- 评价内容
    kb_id        INTEGER     NOT NULL,    -- 关联的知识库主表 id（引用 knowledge_base.id）
    created_at   TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 评价编号唯一（业务编号）
CREATE UNIQUE INDEX IF NOT EXISTS uk_review_num ON review(num);

-- 常用查询索引
CREATE INDEX IF NOT EXISTS idx_review_person ON review(person);
CREATE INDEX IF NOT EXISTS idx_review_kb_id ON review(kb_id);

-- 外键：review.kb_id -> knowledge_base.id
ALTER TABLE review
ADD CONSTRAINT fk_review_kb
FOREIGN KEY (kb_id) REFERENCES knowledge_base(id)
ON DELETE CASCADE;


-- ===============================================================
-- tsvector 刷新函数（在 knowledge_base 或 knowledge_content 变更时调用）
-- 设计：提供一个可重用的刷新函数 refresh_kb_tsv(kb_id)
-- ===============================================================
CREATE OR REPLACE FUNCTION refresh_kb_tsv(p_kb_id INTEGER)
RETURNS VOID AS $$
DECLARE
    v_title    TEXT;
    v_keywords TEXT;
    v_content  TEXT;
BEGIN
    -- 读取主表和正文（可能不存在正文）
    SELECT title, keywords INTO v_title, v_keywords FROM knowledge_base WHERE id = p_kb_id;
    SELECT content INTO v_content FROM knowledge_content WHERE kb_id = p_kb_id;

    -- 插入或更新 knowledge_search 的 tsv 值
    INSERT INTO knowledge_search(kb_id, tsv)
    VALUES (
        p_kb_id,
        setweight(to_tsvector('simple', COALESCE(v_title, '')), 'A')
      || setweight(to_tsvector('simple', COALESCE(v_keywords, '')), 'B')
      || setweight(to_tsvector('simple', COALESCE(v_content, '')), 'C')
    )
    ON CONFLICT (kb_id) DO UPDATE
    SET tsv = EXCLUDED.tsv;
END;
$$ LANGUAGE plpgsql;


-- ===============================================================
-- 触发器：在 knowledge_base 的 INSERT/UPDATE 时刷新对应的 tsv
-- 注意：如果希望 updated_at 自动变化，也可以在下面触发器中设置 NEW.updated_at := NOW()（或由应用层维护）
-- ===============================================================
CREATE OR REPLACE FUNCTION trg_kb_after_change()
RETURNS TRIGGER AS $$
BEGIN
    -- 若是 INSERT/UPDATE，刷新该记录的搜索向量
    PERFORM refresh_kb_tsv(NEW.id);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_kb_after_insert_update
AFTER INSERT OR UPDATE ON knowledge_base
FOR EACH ROW EXECUTE FUNCTION trg_kb_after_change();


-- ===============================================================
-- 触发器：在 knowledge_content 的 INSERT/UPDATE/DELETE 时刷新对应的 tsv
-- ===============================================================
CREATE OR REPLACE FUNCTION trg_kb_content_after_change()
RETURNS TRIGGER AS $$
DECLARE
    target_kb_id INTEGER;
BEGIN
    IF (TG_OP = 'INSERT') THEN
        target_kb_id := NEW.kb_id;
    ELSIF (TG_OP = 'UPDATE') THEN
        target_kb_id := NEW.kb_id;
    ELSIF (TG_OP = 'DELETE') THEN
        target_kb_id := OLD.kb_id;
    END IF;

    PERFORM refresh_kb_tsv(target_kb_id);
    RETURN NULL; -- content table trigger can be AFTER and does not need to modify row
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_kb_content_after_insert_update
AFTER INSERT OR UPDATE ON knowledge_content
FOR EACH ROW EXECUTE FUNCTION trg_kb_content_after_change();

CREATE TRIGGER trg_kb_content_after_delete
AFTER DELETE ON knowledge_content
FOR EACH ROW EXECUTE FUNCTION trg_kb_content_after_change();

