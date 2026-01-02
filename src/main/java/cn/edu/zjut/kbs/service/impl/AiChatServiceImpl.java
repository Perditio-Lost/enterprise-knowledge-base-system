package cn.edu.zjut.kbs.service.impl;

import ai.z.openapi.ZhipuAiClient;
import ai.z.openapi.service.model.*;
import cn.edu.zjut.kbs.dto.ChatRequest;
import cn.edu.zjut.kbs.dto.ChatResponse;
import cn.edu.zjut.kbs.dto.KnowledgeSourceResponse;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.VectorSection;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.service.AiChatService;
import cn.edu.zjut.kbs.service.VectorStorageService;
import cn.edu.zjut.kbs.service.WebSearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private VectorStorageService vectorService;

    @Autowired
    private KnowledgeBaseRepository kbRepository;

    @Autowired(required = false)
    private WebSearchService webSearchService;

    @Value("${zhipuai.model.api-key}") // 必须与 properties 中的左边完全一致
    private String apiKey;

    @Override
    public ChatResponse getAnswer(ChatRequest request) {
        String question = request.getQuestion();
        log.info("====> [AI问答] 开始处理问题: '{}'", question);

        try {
            // 1. 向量搜索
            log.info("----> [1/4] 执行向量搜索...");
            List<VectorSection> sections = vectorService.search(question, 3);
            log.info("----> [1/4] 检索完成，找到 {} 条相关资料", sections.size());

            // 2. 增强上下文并关联元数据
            log.info("----> [2/5] 正在关联主表并拼装上下文...");
            StringBuilder contextBuilder = new StringBuilder();
            List<KnowledgeSourceResponse> sources = new ArrayList<>();

            for (VectorSection sec : sections) {
                // 通过 kbId 关联主表获取标题和上传人
                KnowledgeBase meta = kbRepository.findById(sec.getKbId().intValue()).orElse(null);
                String title = (meta != null) ? meta.getTitle() : "未知文档";
                String uploader = (meta != null) ? meta.getUploader() : "系统";

                contextBuilder.append("【文档标题】: ").append(title)
                        .append("\n【知识片段】: ").append(sec.getSegment()).append("\n\n");

                sources.add(new KnowledgeSourceResponse(title, uploader, sec.getSegment()));
            }

            // 2.5 尝试进行联网搜索
            if (webSearchService != null) {
                log.info("----> [2.5/5] 尝试联网搜索...");
                List<String> webResults = webSearchService.search(question, 3);
                if (!webResults.isEmpty()) {
                    contextBuilder.append("【联网搜索结果】\n");
                    for (String result : webResults) {
                        contextBuilder.append("- ").append(result).append("\n");
                    }
                    contextBuilder.append("\n");
                    log.info("----> [2.5/5] 获取到 {} 条网络搜索结果", webResults.size());
                }
            }

            // 3. 调用智谱 AI SDK (GLM-4-Plus) - 支持联网和深度推理
            log.info("----> [3/5] 正在调用 GLM-4-Plus 接口（深度推理模式）...");
            ZhipuAiClient client = ZhipuAiClient.builder().ofZHIPU().apiKey(apiKey).build();

            String systemPrompt = "你是一个专业的知识库助手。请根据以下知识库资料和网络搜索信息，综合回答用户的问题。\n\n【知识库资料】\n" + contextBuilder.toString();

            ChatCompletionCreateParams params = ChatCompletionCreateParams.builder()
                    .model("glm-4-plus") // 使用 glm-4-plus 支持更强推理能力
                    .messages(Arrays.asList(
                            ChatMessage.builder().role(ChatMessageRole.SYSTEM.value()).content(systemPrompt).build(),
                            ChatMessage.builder().role(ChatMessageRole.USER.value()).content(question).build()
                    ))
                    // .thinking(ChatThinking.builder().type("enabled").build()) // 深度思考需要 SDK 0.4.0+
                    // .webSearch(true) // 联网搜索需要 SDK 0.4.0+ 版本支持
                    .temperature(0.7f)
                    .topP(0.85f)
                    .build();

            ChatCompletionResponse response = client.chat().createChatCompletion(params);

            // 4. 处理结果并输出日志
            if (response.isSuccess()) {
                String aiAnswer = response.getData().getChoices().get(0).getMessage().getContent().toString();
                log.info("----> [4/5] 问答成功结束。回答字数: {}", aiAnswer.length());
                return new ChatResponse(aiAnswer, sources);
            } else {
                log.error("❌ [AI问答] SDK 调用失败: {}", response.getMsg());
                return new ChatResponse("抱歉，智能助手暂时开小差了，请稍后再试。", null);
            }

        } catch (Exception e) {
            log.error("❌ [AI问答] 发生系统级错误", e);
            return new ChatResponse("系统错误，请联系管理员查看日志", null);
        }
    }
}