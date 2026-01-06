-- 给 review 表添加 updated_at 字段
ALTER TABLE review ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITH TIME ZONE;
