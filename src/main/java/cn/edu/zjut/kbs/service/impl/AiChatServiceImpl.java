package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.aichat.ChatRequest;
import cn.edu.zjut.kbs.dto.aichat.ChatResponse;
import cn.edu.zjut.kbs.dto.aichat.KnowledgeSourceResponse;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.VectorSection;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.service.AiChatService;
import cn.edu.zjut.kbs.service.VectorStorageService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private VectorStorageService vectorService;

    @Autowired
    private KnowledgeBaseRepository kbRepository;

    @Autowired
    private cn.edu.zjut.kbs.repository.AccountRepository accountRepository;

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.api-url}")
    private String apiUrl;

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public AiChatServiceImpl() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public ChatResponse getAnswer(ChatRequest request) {
        String question = request.getQuestion();
        Boolean enableWebSearch = request.getEnableWebSearch(); // 是否启用联网搜索
        Boolean enableThinking = request.getEnableThinking();   // 是否启用深度思考
        
        log.info("====> [AI问答] 开始处理问题: '{}' (联网搜索:{}, 深度思考:{})", 
                question, enableWebSearch, enableThinking);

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
                KnowledgeBase meta = kbRepository.findById(sec.getKbId()).orElse(null);  // kbId 已经是 Integer
                String title = (meta != null) ? meta.getTitle() : "未知文档";
                
                // 根据 uploaderId 查找用户名
                String uploader = "系统";
                if (meta != null && meta.getUploaderId() != null) {
                    uploader = accountRepository.findById(meta.getUploaderId())
                            .map(cn.edu.zjut.kbs.entity.Account::getUsername)
                            .orElse("系统");
                }

                contextBuilder.append("【文档标题】: ").append(title)
                        .append("\n【知识片段】: ").append(sec.getSegment()).append("\n\n");

                sources.add(new KnowledgeSourceResponse(title, uploader, sec.getSegment()));
            }

            // 3. 调用智谱 AI HTTP API (GLM-4) - 支持联网搜索和深度思考
            String statusMsg = String.format("联网搜索:%s, 深度思考:%s", 
                enableWebSearch != null && enableWebSearch ? "开" : "关",
                enableThinking != null && enableThinking ? "开" : "关");
            log.info("----> [3/5] 正在调用 GLM-4 HTTP API（{}）...", statusMsg);

            String systemPrompt = "你是一个专业的知识库助手。请根据以下知识库资料和网络搜索信息，综合回答用户的问题。\n\n【知识库资料】\n" + contextBuilder.toString();

            // 构建请求 JSON
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", "glm-4");
            requestBody.put("temperature", 0.7);
            requestBody.put("top_p", 0.85);
            
            // 添加消息
            ArrayNode messagesArray = objectMapper.createArrayNode();
            ObjectNode systemMessage = objectMapper.createObjectNode();
            systemMessage.put("role", "system");
            systemMessage.put("content", systemPrompt);
            messagesArray.add(systemMessage);
            
            ObjectNode userMessage = objectMapper.createObjectNode();
            userMessage.put("role", "user");
            userMessage.put("content", question);
            messagesArray.add(userMessage);
            
            requestBody.set("messages", messagesArray);
            
            // 根据用户选择启用功能
            if (enableWebSearch != null && enableWebSearch) {
                requestBody.put("web_search", true);
                log.info("----> 已启用 GLM-4 联网搜索");
            }
            
            if (enableThinking != null && enableThinking) {
                ObjectNode thinkingConfig = objectMapper.createObjectNode();
                thinkingConfig.put("type", "enabled");
                requestBody.set("thinking", thinkingConfig);
                log.info("----> 已启用深度思考链");
            }

            // 发送 HTTP 请求
            RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.parse("application/json; charset=utf-8")
            );
            
            Request httpRequest = new Request.Builder()
                    .url(apiUrl)
                    .addHeader("Authorization", "Bearer " + apiKey)
                    .addHeader("Content-Type", "application/json")
                    .post(body)
                    .build();

            try (Response httpResponse = httpClient.newCall(httpRequest).execute()) {
                if (!httpResponse.isSuccessful()) {
                    log.error("[AI问答] API 调用失败: HTTP {}", httpResponse.code());
                    return new ChatResponse("抱歉，智能助手暂时开小差了，请稍后再试。", null);
                }

                String responseBody = null;
                if (httpResponse.body() != null) {
                    responseBody = httpResponse.body().string();
                }
                JsonNode responseJson = objectMapper.readTree(responseBody);
                
                // 解析响应
                JsonNode choices = responseJson.path("choices");
                if (choices.isArray() && !choices.isEmpty()) {
                    String aiAnswer = choices.get(0).path("message").path("content").asText();
                    log.info("----> [4/5] 问答成功结束。回答字数: {}", aiAnswer.length());
                    return new ChatResponse(aiAnswer, sources);
                } else {
                    log.error("[AI问答] 响应格式错误");
                    return new ChatResponse("抱歉，智能助手暂时开小差了，请稍后再试。", null);
                }
            }

        } catch (Exception e) {
            log.error("[AI问答] 发生系统级错误", e);
            return new ChatResponse("系统错误，请联系管理员查看日志", null);
        }
    }
}