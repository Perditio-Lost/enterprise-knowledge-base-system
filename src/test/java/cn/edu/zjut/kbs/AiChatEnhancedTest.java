package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.dto.ChatRequest;
import cn.edu.zjut.kbs.dto.ChatResponse;
import cn.edu.zjut.kbs.dto.KnowledgeSourceResponse;
import cn.edu.zjut.kbs.service.AiChatService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * AI对话功能测试（联网+推理模式）
 */
@Slf4j
@SpringBootTest
public class AiChatEnhancedTest {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 测试1: 基于知识库的基础问答
     */
    @Test
    public void testBasicQuestion() {
        log.info("\n========================================");
        log.info("测试1: 基础知识库问答");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("Spring Boot的核心特性有哪些？");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试2: 需要联网查询最新信息的问题
     */
    @Test
    public void testWebSearchQuestion() {
        log.info("\n========================================");
        log.info("测试2: 联网查询最新信息");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("Spring Boot 3.0 相比 2.x 版本有哪些重大更新？请结合最新的官方信息回答。");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试3: 需要深度推理的复杂问题
     */
    @Test
    public void testReasoningQuestion() {
        log.info("\n========================================");
        log.info("测试3: 深度推理复杂问题");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("在微服务架构中，如果要实现高可用性，应该如何设计缓存策略？请结合Redis和数据库的特点分析。");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试4: 跨领域综合问题
     */
    @Test
    public void testCrossDomainQuestion() {
        log.info("\n========================================");
        log.info("测试4: 跨领域综合问题");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("如果要构建一个容器化的微服务系统，使用Docker部署Spring Boot应用，应该注意哪些要点？");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试5: 实战场景问题
     */
    @Test
    public void testPracticalQuestion() {
        log.info("\n========================================");
        log.info("测试5: 实战场景问题");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("在开发RESTful API时，如何设计合理的错误处理机制？请给出具体的实践建议。");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试6: 技术选型问题
     */
    @Test
    public void testTechSelectionQuestion() {
        log.info("\n========================================");
        log.info("测试6: 技术选型问题");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("前端框架选择Vue.js还是React？请从学习曲线、生态系统、性能等方面对比分析。");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试7: 性能优化问题
     */
    @Test
    public void testPerformanceQuestion() {
        log.info("\n========================================");
        log.info("测试7: 性能优化问题");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("MySQL数据库查询慢，应该从哪些方面进行优化？请结合实际案例说明。");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 测试8: 最新技术趋势问题（需要联网）
     */
    @Test
    public void testLatestTrendQuestion() {
        log.info("\n========================================");
        log.info("测试8: 最新技术趋势（联网查询）");
        log.info("========================================");

        ChatRequest request = new ChatRequest();
        request.setQuestion("2024年机器学习领域有哪些重要的技术突破？请介绍最新的进展。");

        ChatResponse response = aiChatService.getAnswer(request);
        printResponse(response);
    }

    /**
     * 打印响应结果
     */
    private void printResponse(ChatResponse response) {
        log.info("\n【AI回答】");
        log.info("{}", response.getAnswer());

        if (response.getSources() != null && !response.getSources().isEmpty()) {
            log.info("\n【知识来源】（共{}个）", response.getSources().size());
            for (int i = 0; i < response.getSources().size(); i++) {
                KnowledgeSourceResponse source = response.getSources().get(i);
                log.info("{}. 文档: {}", i + 1, source.getTitle());
                log.info("   上传人: {}", source.getUploader());
                String segment = source.getContent().length() > 100 
                    ? source.getContent().substring(0, 100) 
                    : source.getContent();
                log.info("   片段: {}...", segment);
            }
        } else {
            log.info("\n【知识来源】: 无");
        }
        log.info("\n========================================\n");
    }
}
