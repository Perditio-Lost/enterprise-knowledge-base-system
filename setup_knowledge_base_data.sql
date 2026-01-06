-- 插入知识库测试数据
-- 确保在使用评论功能前先有知识库数据

-- ========================================
-- 0. 确保测试账号存在（如果不存在则创建）
-- ========================================

-- 插入测试账号（如果已存在则忽略）
INSERT INTO account (username, password, email, role, created_at, updated_at)
VALUES 
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'admin@test.com', 'ADMIN', NOW(), NOW()),
('developer', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'developer@test.com', 'USER', NOW(), NOW())
ON CONFLICT (username) DO NOTHING;

-- ========================================
-- 1. 插入知识库主表数据 (knowledge_base)
-- ========================================

INSERT INTO knowledge_base (num, title, keywords, uploader, uploaded_at, updated_at, views, favorites) VALUES
('KB001', 'Spring Boot 核心技术', 'Spring Boot,Java,框架', 'admin', NOW(), NOW(), 120, 15),
('KB002', '数据库设计与优化', 'PostgreSQL,数据库,性能优化', 'admin', NOW(), NOW(), 85, 10),
('KB003', 'AI 集成开发指南', '人工智能,API,集成', 'developer', NOW(), NOW(), 95, 12)
ON CONFLICT (num) DO NOTHING;

-- ========================================
-- 2. 插入知识库内容 (knowledge_content)
-- ========================================

INSERT INTO knowledge_content (kb_id, content) VALUES
(1, 'Spring Boot 是一个开源的 Java 框架，用于简化 Spring 应用程序的创建和部署。它提供了自动配置、起步依赖和内嵌服务器等特性，使开发者能够快速构建生产级的应用程序。

Spring Boot 3.0 引入了对 Java 17 的支持，并优化了原生镜像编译。项目通常使用 Maven 或 Gradle 作为构建工具。配置文件支持 application.properties 和 application.yml 两种格式。

Spring Boot Actuator 提供了生产级的监控和管理功能，可以通过 HTTP 端点访问应用的健康状态、指标信息等。'),

(2, 'PostgreSQL 是一个功能强大的开源关系型数据库管理系统。它支持事务、外键、子查询、触发器和视图等高级特性。

在性能优化方面，合理使用索引是关键。B-tree 索引适用于大多数场景，GiST 和 GIN 索引适用于全文搜索和数组类型。

数据库设计时应遵循范式理论，避免数据冗余和更新异常。通常建议设计到第三范式（3NF）。连接池配置对性能影响显著，HikariCP 是 Spring Boot 默认的连接池，其配置参数包括 maximum-pool-size、connection-timeout 等。'),

(3, 'AI 模型集成通常通过 REST API 或 SDK 实现。智谱 AI 提供了 GLM-4 系列模型，支持对话、文本生成和代码生成等功能。

集成时需要配置 API Key，并处理请求限流、超时和错误重试等场景。向量数据库（如 pgvector）可用于存储和检索文本的语义向量。

RAG（检索增强生成）是一种结合知识库检索和大语言模型生成的技术。其工作流程包括：
1) 用户提问
2) 向量化查询
3) 相似度检索
4) 构建上下文
5) 调用 LLM 生成答案

这种方式可以减少幻觉，提高答案的准确性和时效性。')
ON CONFLICT (kb_id) DO NOTHING;

-- ========================================
-- 3. 查询验证
-- ========================================

-- 查看插入的知识库数据
SELECT id, num, title, uploader, views FROM knowledge_base ORDER BY id;

-- 统计知识库内容
SELECT kb.id, kb.title, 
       CASE WHEN kc.content IS NOT NULL THEN '有内容' ELSE '无内容' END as has_content
FROM knowledge_base kb
LEFT JOIN knowledge_content kc ON kb.id = kc.kb_id
ORDER BY kb.id;
