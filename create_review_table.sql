-- 创建评论表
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
CREATE INDEX IF NOT EXISTS idx_review_created_at ON review(created_at DESC);

-- 外键：review.kb_id -> knowledge_base.id
ALTER TABLE review
ADD CONSTRAINT fk_review_kb
FOREIGN KEY (kb_id) REFERENCES knowledge_base(id)
ON DELETE CASCADE;

-- 添加注释
COMMENT ON TABLE review IS '评价表';
COMMENT ON COLUMN review.id IS '主键ID';
COMMENT ON COLUMN review.num IS '评价编号（业务唯一编号）';
COMMENT ON COLUMN review.person IS '评价人';
COMMENT ON COLUMN review.review_date IS '评价日期';
COMMENT ON COLUMN review.context IS '评价内容';
COMMENT ON COLUMN review.kb_id IS '关联的知识库ID';
COMMENT ON COLUMN review.created_at IS '创建时间';
