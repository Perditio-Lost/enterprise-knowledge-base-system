package cn.edu.zjut.kbs;

import cn.edu.zjut.kbs.dto.ChatRequest;
import cn.edu.zjut.kbs.dto.ChatResponse;
import cn.edu.zjut.kbs.service.AiChatService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * AI 问答功能集成测试
 */
@Slf4j
@SpringBootTest
class AiChatTest {

    @Autowired
    private AiChatService aiChatService;

    @Test
    void testGetAnswer() {
        // 1. 准备请求数据
        ChatRequest request = new ChatRequest();
        // 这里的提问内容建议与你之前上传到数据库的知识点相关
        request.setQuestion("请简要说明知识库中关于XXX的内容");

        log.info(">>>> [测试开始] 发起 AI 提问: '{}'", request.getQuestion());

        try {
            // 2. 执行业务逻辑
            ChatResponse response = aiChatService.getAnswer(request);

            // 3. 输出结果
            log.info(">>>> [测试成功] AI 回答内容如下：\n{}", response.getAnswer());

            if (response.getSources() != null && !response.getSources().isEmpty()) {
                log.info(">>>> [参考来源] 共命中 {} 条资料：", response.getSources().size());
                response.getSources().forEach(s ->
                        log.info("   - 标题: 《{}》 | 上传人: {}", s.getTitle(), s.getUploader())
                );
            } else {
                log.warn(">>>> [注意] 检索未命中任何本地知识片段。");
            }
        } catch (Exception e) {
            log.error(">>>> [测试失败] 运行过程中出现异常：", e);
        }
    }
}