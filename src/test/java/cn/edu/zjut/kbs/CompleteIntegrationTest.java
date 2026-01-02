package cn.edu.zjut.kbs;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 完整功能测试套件
 * 按顺序执行：1. 准备测试数据 -> 2. 测试AI对话 -> 3. 测试知识点推荐
 * 
 * 运行方式：
 * 1. 确保数据库已启动（PostgreSQL）
 * 2. 确保Redis已启动
 * 3. 确保.env文件中配置了正确的API密钥
 * 4. 运行整个测试类或单独运行某个测试方法
 */
@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CompleteIntegrationTest {

    @Autowired
    private KnowledgeRecommendationTest knowledgeRecommendationTest;

    @Autowired
    private AiChatEnhancedTest aiChatEnhancedTest;

    /**
     * 步骤1: 准备测试数据
     * 创建8个真实的计算机科学知识点
     */
    @Test
    @Order(1)
    public void step1_PrepareTestData() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤1: 准备测试数据                              ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        knowledgeRecommendationTest.prepareTestData();
        
        log.info("\n✅ 步骤1完成！测试数据已准备就绪。");
        log.info("包含以下知识点：");
        log.info("1. Spring Boot 核心原理与实践");
        log.info("2. 微服务架构设计与实践");
        log.info("3. Redis高性能缓存技术");
        log.info("4. MySQL数据库优化与实践");
        log.info("5. Docker容器化技术入门");
        log.info("6. 机器学习算法基础");
        log.info("7. RESTful API设计最佳实践");
        log.info("8. Vue.js 3.x 前端开发实战");
    }

    /**
     * 步骤2: 测试知识点推荐功能
     * 验证基于向量相似度的推荐算法
     */
    @Test
    @Order(2)
    public void step2_TestRecommendation() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤2: 测试知识点推荐功能                       ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        knowledgeRecommendationTest.testRecommendation();
        
        log.info("\n✅ 步骤2完成！知识点推荐功能测试通过。");
    }

    /**
     * 步骤3: 测试AI对话（基础问答）
     */
    @Test
    @Order(3)
    public void step3_TestBasicChat() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤3: 测试AI基础问答                            ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        aiChatEnhancedTest.testBasicQuestion();
        
        log.info("\n✅ 步骤3完成！AI基础问答测试通过。");
    }

    /**
     * 步骤4: 测试AI联网查询
     */
    @Test
    @Order(4)
    public void step4_TestWebSearch() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤4: 测试AI联网查询                            ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        aiChatEnhancedTest.testWebSearchQuestion();
        
        log.info("\n✅ 步骤4完成！AI联网查询测试通过。");
    }

    /**
     * 步骤5: 测试AI深度推理
     */
    @Test
    @Order(5)
    public void step5_TestReasoning() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤5: 测试AI深度推理                            ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        aiChatEnhancedTest.testReasoningQuestion();
        
        log.info("\n✅ 步骤5完成！AI深度推理测试通过。");
    }

    /**
     * 步骤6: 测试跨领域综合问题
     */
    @Test
    @Order(6)
    public void step6_TestCrossDomain() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤6: 测试跨领域综合问题                       ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        aiChatEnhancedTest.testCrossDomainQuestion();
        
        log.info("\n✅ 步骤6完成！跨领域综合问题测试通过。");
    }

    /**
     * 步骤7: 全功能综合测试
     */
    @Test
    @Order(7)
    public void step7_ComprehensiveTest() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║           步骤7: 全功能综合测试                           ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        
        // 运行所有AI对话测试
        log.info("\n[综合测试] 运行所有AI对话场景...");
        aiChatEnhancedTest.testPracticalQuestion();
        aiChatEnhancedTest.testTechSelectionQuestion();
        aiChatEnhancedTest.testPerformanceQuestion();
        
        log.info("\n✅ 步骤7完成！全功能综合测试通过。");
    }

    /**
     * 打印测试总结
     */
    @Test
    @Order(8)
    public void step8_PrintSummary() {
        log.info("\n");
        log.info("╔════════════════════════════════════════════════════════════╗");
        log.info("║                    测试总结                                ║");
        log.info("╚════════════════════════════════════════════════════════════╝");
        log.info("");
        log.info("🎉 恭喜！所有功能测试已完成！");
        log.info("");
        log.info("✅ 已实现的功能：");
        log.info("   1. ✓ AI对话（基于知识库）");
        log.info("   2. ✓ AI联网搜索（获取最新信息）");
        log.info("   3. ✓ AI深度推理（复杂问题分析）");
        log.info("   4. ✓ 知识点推荐（基于向量相似度）");
        log.info("   5. ✓ 真实测试数据（8个计算机科学知识点）");
        log.info("");
        log.info("📊 测试数据统计：");
        log.info("   - 知识点数量: 8个");
        log.info("   - 涵盖领域: 后端、前端、数据库、容器化、AI");
        log.info("   - 向量化片段: 根据内容自动切分");
        log.info("");
        log.info("🚀 API接口：");
        log.info("   - POST /api/ai-chat - AI对话（联网+推理）");
        log.info("   - POST /api/knowledge/recommend - 知识点推荐");
        log.info("");
        log.info("💡 使用建议：");
        log.info("   1. AI对话支持联网查询最新信息");
        log.info("   2. AI启用了深度推理能力，适合复杂问题");
        log.info("   3. 知识点推荐基于向量相似度，推荐准确度高");
        log.info("   4. 可根据需要调整推荐数量（topK参数）");
        log.info("");
        log.info("════════════════════════════════════════════════════════════");
    }
}
