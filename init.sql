-- ===============================================================
-- 先删除已存在的对象（表/类型/索引/触发器/函数）
-- ===============================================================

-- 删除触发器
DROP TRIGGER IF EXISTS trg_lines_nodeup_check ON lines;

-- 删除触发器函数
DROP FUNCTION IF EXISTS check_nodeup_is_tag() CASCADE;

-- 删除索引
DROP INDEX IF EXISTS idx_account_role;
DROP INDEX IF EXISTS uk_review_num;
DROP INDEX IF EXISTS idx_review_person;
DROP INDEX IF EXISTS idx_review_kb_id;

-- 删除表（按外键依赖顺序）
DROP TABLE IF EXISTS lines CASCADE;
DROP TABLE IF EXISTS nodes CASCADE;
DROP TABLE IF EXISTS knowledge_content CASCADE;
DROP TABLE IF EXISTS knowledge_base CASCADE;
DROP TABLE IF EXISTS review CASCADE;
DROP TABLE IF EXISTS account CASCADE;

-- 删除类型
DROP TYPE IF EXISTS enum_role;


-- ===============================================================
-- ENUM：账号角色类型（root = 超管、manager = 管理员、user = 普通用户）
-- ===============================================================
-- 注意：PostgreSQL中的枚举类型语法与H2略有不同
CREATE TYPE enum_role AS ENUM ('root', 'manager', 'user');


-- ===============================================================
-- 1. 账号表：account
-- ===============================================================
CREATE TABLE account (
    id          SERIAL PRIMARY KEY,                   
    username    VARCHAR(50) NOT NULL UNIQUE,          
    pwd_hash    CHAR(60)    NOT NULL,                 
    role        enum_role   NOT NULL,                 
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()    
);

CREATE INDEX IF NOT EXISTS idx_account_role ON account(role);


-- ===============================================================
-- 4.1 knowledge_base：知识库主表（元数据）
-- ===============================================================
CREATE TABLE knowledge_base (
    id          SERIAL PRIMARY KEY,                  
    num         VARCHAR(32) NOT NULL UNIQUE,         
    title       TEXT NOT NULL,                       
    keywords    TEXT,                                
    uploader    VARCHAR(50) REFERENCES account(username), 
    uploaded_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),  
    updated_at  TIMESTAMPTZ NOT NULL DEFAULT NOW(),  
    views       INTEGER NOT NULL DEFAULT 0,          
    favorites   INTEGER NOT NULL DEFAULT 0           
);


-- ===============================================================
-- 4.2 knowledge_content：正文（大文本）
-- ===============================================================
CREATE TABLE knowledge_content (
    kb_id    INTEGER PRIMARY KEY
             REFERENCES knowledge_base(id)
             ON DELETE CASCADE,
    content  TEXT NOT NULL
);


-- ===============================================================
-- 3. 树结构：nodes / lines 表（Node/Line）
-- ===============================================================
CREATE TABLE nodes (
    id   SERIAL PRIMARY KEY,   
    text TEXT,                
    type VARCHAR(50) NOT NULL 
);

CREATE TABLE lines (
    id        SERIAL PRIMARY KEY,
    nodeup    INTEGER NOT NULL,      
    nodedown  INTEGER NOT NULL,      
    FOREIGN KEY (nodeup) REFERENCES nodes(id) ON DELETE CASCADE,
    FOREIGN KEY (nodedown) REFERENCES nodes(id) ON DELETE CASCADE
);

-- 注意：PostgreSQL中创建函数的语法稍有不同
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
-- ===============================================================
CREATE TABLE review (
    id           SERIAL PRIMARY KEY,          -- 主键
    num          VARCHAR(32) NOT NULL,        -- 评价编号（业务唯一编号）
    person       VARCHAR(50) NOT NULL         -- 评价人，外键引用 account.username
                 REFERENCES account(username) ON DELETE CASCADE,
    review_date  DATE        NOT NULL,        -- 评价日期
    context      TEXT,                        -- 评价内容
    kb_id        INTEGER     NOT NULL,        -- 关联的知识库主表 id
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