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
        Boolean enableWebSearch = request.getEnableWebSearch();
        Boolean enableThinking = request.getEnableThinking();
        Integer currentKbId = request.getCurrentKbId();
        String searchMode = request.getSearchMode();
        
        log.info("====> [AI问答] 开始处理问题: '{}' (联网搜索:{}, 深度思考:{}, 当前KB:{}, 搜索模式:{})", 
                question, enableWebSearch, enableThinking, currentKbId, searchMode);

        try {
            // 1. 智能判断搜索模式（如果未指定）
            if (searchMode == null && currentKbId != null) {
                searchMode = detectSearchMode(question);
                log.info("----> 智能判断搜索模式: {}", searchMode);
            }
            
            // 2. 获取当前知识信息（用于上下文）
            KnowledgeBase currentKb = null;
            if (currentKbId != null) {
                currentKb = kbRepository.findById(currentKbId).orElse(null);
                if (currentKb != null) {
                    log.info("----> 当前知识: [{}] {}", currentKb.getId(), currentKb.getTitle());
                }
            }
            
            // 3. 执行向量搜索
            log.info("----> [1/4] 执行向量搜索...");
            List<VectorSection> sections = new ArrayList<>();
            
            if ("current".equals(searchMode) && currentKbId != null) {
                // 只搜索当前知识
                sections = vectorService.searchByKbId(currentKbId, question, 5);
                log.info("----> [1/4] 当前知识检索完成，找到 {} 条相关资料", sections.size());
            } else {
                // 搜索所有知识
                sections = vectorService.search(question, "all".equals(searchMode) ? 5 : 3);
                log.info("----> [1/4] 全局检索完成，找到 {} 条相关资料", sections.size());
            }

            // 4. 增强上下文并关联元数据
            log.info("----> [2/4] 正在关联主表并拼装上下文...");
            StringBuilder contextBuilder = new StringBuilder();
            List<KnowledgeSourceResponse> sources = new ArrayList<>();

            for (VectorSection sec : sections) {
                KnowledgeBase meta = kbRepository.findById(sec.getKbId()).orElse(null);
                String title = (meta != null) ? meta.getTitle() : "未知文档";
                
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

            // 5. 构建系统提示词
            String systemPrompt = buildSystemPrompt(currentKb, searchMode, contextBuilder.toString());
            
            // 6. 调用智谱 AI
            String statusMsg = String.format("联网搜索:%s, 深度思考:%s", 
                enableWebSearch != null && enableWebSearch ? "开" : "关",
                enableThinking != null && enableThinking ? "开" : "关");
            log.info("----> [3/4] 正在调用 GLM-4 HTTP API（{}）...", statusMsg);

            // 构建请求 JSON
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", "glm-4-plus");  // 使用 glm-4-plus 获得更好的联网效果
            requestBody.put("temperature", 0.7);
            requestBody.put("top_p", 0.85);
            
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
            
            // 启用联网搜索
            if (enableWebSearch != null && enableWebSearch) {
                ObjectNode toolsArray = objectMapper.createObjectNode();
                toolsArray.put("type", "web_search");
                ArrayNode toolsList = objectMapper.createArrayNode();
                toolsList.add(toolsArray);
                requestBody.set("tools", toolsList);
                log.info("----> 已启用 GLM-4-Plus 联网搜索");
            }
            
            // 启用深度思考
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
                
                JsonNode choices = responseJson.path("choices");
                if (choices.isArray() && !choices.isEmpty()) {
                    String aiAnswer = choices.get(0).path("message").path("content").asText();
                    log.info("----> [4/4] 问答成功结束。回答字数: {}", aiAnswer.length());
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
    
    /**
     * 智能判断搜索模式
     */
    private String detectSearchMode(String question) {
        String q = question.toLowerCase();
        
        // 说明需要综合搜索
        if (q.contains("综合") || q.contains("所有知识") || q.contains("整体") || 
            q.contains("总结") || q.contains("全局") || q.contains("所有资料")) {
            return "all";
        }
        
        // 明确指向当前知识
        if (q.contains("这个") || q.contains("这篇") || q.contains("这份") || 
            q.contains("当前") || q.contains("本文") || q.contains("介绍")) {
            return "current";
        }
        
        // 默认使用当前知识
        return "current";
    }
    
    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(KnowledgeBase currentKb, String searchMode, String context) {
        StringBuilder prompt = new StringBuilder();
        
        // 基础角色定位
        prompt.append("# 角色定位\n");
        prompt.append("你是 KBS （Knowledge Base System） 智能知识库助手，专业、友好、严谨。\n\n");
        
        // 核心能力
        prompt.append("# 核心能力\n");
        prompt.append("1. **知识解答**: 基于知识库内容精准回答问题\n");
        prompt.append("2. **上下文理解**: 感知用户所在的知识详情页，提供针对性回答\n");
        prompt.append("3. **联网增强**: 当启用联网搜索时，结合知识库和实时信息给出全面回答\n");
        prompt.append("4. **清晰引用**: 明确标注信息来源，区分知识库内容和网络信息\n\n");
        
        // 当前知识上下文
        if (currentKb != null) {
            prompt.append("# 当前知识上下文\n");
            prompt.append("用户正在查看的知识：\n");
            prompt.append("- **标题**: ").append(currentKb.getTitle()).append("\n");
            if (currentKb.getKeywords() != null) {
                prompt.append("- **关键词**: ").append(currentKb.getKeywords()).append("\n");
            }
            if (currentKb.getTags() != null && currentKb.getTags().length > 0) {
                prompt.append("- **标签**: ").append(String.join(", ", currentKb.getTags())).append("\n");
            }
            prompt.append("\n");
        }
        
        // 搜索范围说明
        if ("current".equals(searchMode)) {
            prompt.append("# 搜索范围\n");
            prompt.append("本次回答**仅基于当前知识**的内容。如果问题与当前知识无关，请提示用户。\n\n");
        } else if ("all".equals(searchMode)) {
            prompt.append("# 搜索范围\n");
            prompt.append("本次回答基于**整个知识库**的相关内容，会搜索所有知识文档。\n\n");
        }
        
        // 知识库资料
        prompt.append("# 知识库资料\n");
        prompt.append(context);
        prompt.append("\n");
        
        // 回答原则
        prompt.append("# 回答原则\n");
        prompt.append("1. **准确性**: 优先使用知识库资料，确保信息准确\n");
        prompt.append("2. **结构化**: 使用清晰的格式，合理分段，必要时使用列表\n");
        prompt.append("3. **引用源**: 明确指出信息来源（知识库/网络）\n");
        prompt.append("4. **简洁明了**: 直接回答问题，避免冗余\n");
        prompt.append("5. **诚实谦虚**: 如果知识库中没有相关信息，请明确告知用户\n");
        prompt.append("6. **专业友好**: 使用专业术语但保持通俗易懂\n\n");
        
        // 特殊情况处理
        prompt.append("# 特殊情况\n");
        prompt.append("- 当用户问“这是什么”、“介绍一下”时，优先介绍当前知识\n");
        prompt.append("- 当用户问“推荐相关知识”时，回复: “我会为您查找相关知识，请稍候...”\n");
        prompt.append("- 如果启用了联网搜索，请在回答中明确区分知识库内容和网络信息\n");
        
        return prompt.toString();
    }
}