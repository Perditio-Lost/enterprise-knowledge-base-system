package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.dto.KnowledgeRecommendationResponse;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.service.KnowledgeRecommendationService;
import cn.edu.zjut.kbs.service.VectorStorageService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 知识点推荐功能测试
 */
@Slf4j
@SpringBootTest
public class KnowledgeRecommendationTest {

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @Autowired
    private KnowledgeContentRepository knowledgeContentRepository;

    @Autowired
    private VectorStorageService vectorStorageService;

    @Autowired
    private KnowledgeRecommendationService recommendationService;

    /**
     * 准备测试数据：插入一些真实的计算机科学知识点
     */
    @Test
    public void prepareTestData() {
        log.info("====> 开始准备测试数据...");

        // 知识点1: Spring Boot
        createKnowledge(
                "KB-2024-001",
                "Spring Boot 核心原理与实践",
                "Spring Boot, Java, 微服务, 自动配置",
                "Spring Boot是基于Spring框架的快速开发脚手架，它简化了Spring应用的初始搭建和开发过程。" +
                        "Spring Boot采用约定优于配置的理念，提供了自动配置功能，能够自动配置Spring和第三方库。" +
                        "核心特性包括：1. 独立运行的Spring应用；2. 内嵌Tomcat、Jetty等容器；3. 提供starter简化依赖管理；" +
                        "4. 自动配置Spring；5. 提供生产级别的监控功能。Spring Boot广泛应用于微服务架构中，" +
                        "配合Spring Cloud可以快速构建分布式系统。"
        );

        // 知识点2: 微服务架构
        createKnowledge(
                "KB-2024-002",
                "微服务架构设计与实践",
                "微服务, 分布式系统, 服务治理, Spring Cloud",
                "微服务架构是一种将单一应用程序划分为一组小型服务的方法，每个服务运行在独立的进程中，" +
                        "服务之间采用轻量级通信机制（通常是HTTP RESTful API）进行交互。" +
                        "微服务架构的优势包括：1. 服务独立部署和扩展；2. 技术栈灵活选择；3. 故障隔离性好；4. 便于团队协作。" +
                        "常见的微服务框架包括Spring Cloud、Dubbo等。实施微服务需要考虑服务拆分、服务通信、" +
                        "服务发现、配置中心、API网关、链路追踪等技术要点。"
        );

        // 知识点3: Redis缓存
        createKnowledge(
                "KB-2024-003",
                "Redis高性能缓存技术",
                "Redis, 缓存, NoSQL, 数据库",
                "Redis是一个开源的内存数据结构存储系统，可以用作数据库、缓存和消息中间件。" +
                        "Redis支持多种数据结构：字符串、哈希、列表、集合、有序集合等。" +
                        "主要特性包括：1. 极高的读写性能；2. 支持数据持久化；3. 支持主从复制；4. 支持Lua脚本；" +
                        "5. 支持发布订阅模式。在实际应用中，Redis常用于缓存热点数据、会话管理、排行榜、" +
                        "计数器、分布式锁等场景。合理使用Redis可以显著提升系统性能。"
        );

        // 知识点4: MySQL数据库
        createKnowledge(
                "KB-2024-004",
                "MySQL数据库优化与实践",
                "MySQL, 数据库, SQL优化, 索引",
                "MySQL是世界上最流行的开源关系型数据库管理系统。数据库优化是提升系统性能的关键。" +
                        "优化策略包括：1. 索引优化 - 创建合适的索引、避免索引失效；2. SQL优化 - 避免全表扫描、" +
                        "优化JOIN查询；3. 表结构设计 - 合理设计字段类型、避免冗余；4. 参数调优 - 调整缓冲池大小、" +
                        "连接数等；5. 分库分表 - 处理大数据量场景。常用的存储引擎包括InnoDB和MyISAM，" +
                        "InnoDB支持事务和行级锁，适合高并发场景。"
        );

        // 知识点5: Docker容器化
        createKnowledge(
                "KB-2024-005",
                "Docker容器化技术入门",
                "Docker, 容器, DevOps, 微服务部署",
                "Docker是一个开源的容器化平台，可以将应用及其依赖打包到轻量级、可移植的容器中。" +
                        "核心概念包括：1. 镜像（Image）- 应用的只读模板；2. 容器（Container）- 镜像的运行实例；" +
                        "3. 仓库（Registry）- 存储镜像的地方。Docker的优势在于环境一致性、快速部署、" +
                        "资源隔离和高效利用。常用命令包括docker build、docker run、docker ps等。" +
                        "Docker与微服务架构天然契合，配合Kubernetes可以实现容器编排和自动化部署。"
        );

        // 知识点6: 机器学习基础
        createKnowledge(
                "KB-2024-006",
                "机器学习算法基础",
                "机器学习, 人工智能, 算法, Python",
                "机器学习是人工智能的核心分支，使计算机能够从数据中学习并做出预测。" +
                        "主要分为三类：1. 监督学习 - 如线性回归、逻辑回归、决策树、支持向量机；" +
                        "2. 无监督学习 - 如K-means聚类、PCA降维；3. 强化学习 - 通过奖励机制学习最优策略。" +
                        "常用的机器学习库包括scikit-learn、TensorFlow、PyTorch等。" +
                        "机器学习的典型流程包括数据收集、数据预处理、特征工程、模型训练、模型评估和模型部署。"
        );

        // 知识点7: RESTful API设计
        createKnowledge(
                "KB-2024-007",
                "RESTful API设计最佳实践",
                "RESTful, API设计, HTTP, Web服务",
                "REST（Representational State Transfer）是一种软件架构风格，用于设计网络应用的API。" +
                        "RESTful API设计原则：1. 使用HTTP方法 - GET查询、POST创建、PUT更新、DELETE删除；" +
                        "2. 资源导向 - URL表示资源而非操作；3. 无状态 - 每个请求独立完整；" +
                        "4. 统一接口 - 标准化的资源操作方式。设计要点包括：合理的URL设计、HTTP状态码使用、" +
                        "版本控制、错误处理、安全认证等。良好的API设计能够提高系统的可维护性和可扩展性。"
        );

        // 知识点8: Vue.js前端框架
        createKnowledge(
                "KB-2024-008",
                "Vue.js 3.x 前端开发实战",
                "Vue.js, 前端框架, JavaScript, MVVM",
                "Vue.js是一个渐进式JavaScript框架，用于构建用户界面。Vue 3.x引入了Composition API，" +
                        "提供了更灵活的代码组织方式。核心特性包括：1. 响应式数据绑定；2. 组件化开发；" +
                        "3. 虚拟DOM；4. 指令系统（v-if、v-for、v-model等）。Vue生态包括Vue Router（路由管理）、" +
                        "Vuex/Pinia（状态管理）、Vite（构建工具）等。Vue的优势在于上手简单、文档完善、" +
                        "性能优秀，适合构建单页应用（SPA）和复杂的前端项目。"
        );

        log.info("====> 测试数据准备完成！");
    }

    /**
     * 创建知识点的辅助方法
     */
    private void createKnowledge(String num, String title, String keywords, String content) {
        try {
            // 检查是否已存在
            if (knowledgeBaseRepository.findByNum(num).isPresent()) {
                log.info("----> 知识点 {} 已存在，跳过", num);
                return;
            }

            // 创建知识库元数据
            KnowledgeBase kb = new KnowledgeBase();
            kb.setNum(num);
            kb.setTitle(title);
            kb.setKeywords(keywords);
            kb.setUploader("admin");
            kb.setUploadedAt(OffsetDateTime.now());
            kb.setUpdatedAt(OffsetDateTime.now());
            kb.setViews((int) (Math.random() * 1000));
            kb.setFavorites((int) (Math.random() * 100));

            KnowledgeBase savedKb = knowledgeBaseRepository.save(kb);
            log.info("----> 创建知识库元数据: {}", title);

            // 创建知识内容
            KnowledgeContent kc = new KnowledgeContent();
            kc.setKbId(savedKb.getId());
            kc.setContent(content);
            knowledgeContentRepository.save(kc);
            log.info("----> 创建知识内容");

            // 向量化并存储
            vectorStorageService.handleFileUpload(savedKb.getId().longValue(), content);
            log.info("----> 向量化完成: {}", title);

        } catch (Exception e) {
            log.error("❌ 创建知识点失败: {}", title, e);
        }
    }

    /**
     * 测试知识点推荐功能
     */
    @Test
    public void testRecommendation() {
        log.info("====> 开始测试知识点推荐功能...");

        // 测试1: 为"Spring Boot"推荐相关知识点
        testRecommendForKnowledge("KB-2024-001", "Spring Boot 核心原理与实践");

        // 测试2: 为"机器学习"推荐相关知识点
        testRecommendForKnowledge("KB-2024-006", "机器学习算法基础");

        // 测试3: 为"Vue.js"推荐相关知识点
        testRecommendForKnowledge("KB-2024-008", "Vue.js 3.x 前端开发实战");
    }

    private void testRecommendForKnowledge(String num, String title) {
        log.info("\n========================================");
        log.info("为「{}」推荐相关知识点", title);
        log.info("========================================");

        KnowledgeBase kb = knowledgeBaseRepository.findByNum(num).orElse(null);
        if (kb == null) {
            log.warn("知识点不存在: {}", num);
            return;
        }

        List<KnowledgeRecommendationResponse> recommendations =
                recommendationService.recommendKnowledge(kb.getId(), 5);

        log.info("\n推荐结果（共{}个）：", recommendations.size());
        for (int i = 0; i < recommendations.size(); i++) {
            KnowledgeRecommendationResponse rec = recommendations.get(i);
            log.info("{}. {} (相似度: {}, 浏览量: {}, 收藏量: {})",
                    i + 1,
                    rec.getTitle(),
                    rec.getSimilarityScore(),
                    rec.getViews(),
                    rec.getFavorites()
            );
            log.info("   关键词: {}", rec.getKeywords());
        }
    }
}
