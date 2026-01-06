-- 插入测试评论数据（假设已有知识库ID为1和用户admin）
-- 请根据实际的 kb_id 和 person 修改

INSERT INTO review (num, person, review_date, context, kb_id, created_at) VALUES
('RV20260105TEST001', 'admin', CURRENT_DATE - INTERVAL '5 days', '这个知识点讲解得很清楚，非常有帮助！', 1, NOW() - INTERVAL '5 days'),
('RV20260105TEST002', 'admin', CURRENT_DATE - INTERVAL '4 days', '感谢分享，已收藏', 1, NOW() - INTERVAL '4 days'),
('RV20260105TEST003', 'testuser', CURRENT_DATE - INTERVAL '3 days', '有几个地方不太明白，能详细说明一下吗？', 1, NOW() - INTERVAL '3 days'),
('RV20260105TEST004', 'admin', CURRENT_DATE - INTERVAL '2 days', '建议增加一些实际案例', 1, NOW() - INTERVAL '2 days'),
('RV20260105TEST005', 'testuser', CURRENT_DATE - INTERVAL '1 day', '非常实用的内容，期待更多相关主题', 1, NOW() - INTERVAL '1 day');

-- 查询验证（按时间倒序）
SELECT * FROM review ORDER BY created_at DESC;
