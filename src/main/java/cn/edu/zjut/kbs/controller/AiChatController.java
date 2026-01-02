package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.ChatRequest;
import cn.edu.zjut.kbs.dto.ChatResponse;
import cn.edu.zjut.kbs.dto.KnowledgeRecommendationRequest;
import cn.edu.zjut.kbs.dto.KnowledgeRecommendationResponse;
import cn.edu.zjut.kbs.service.AiChatService;
import cn.edu.zjut.kbs.service.KnowledgeRecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
// 🔴 修改这一行：将 origins 改为 originPatterns，并显式开启 allowCredentials
// 这样可以兼容 Cookie/Token 且避免报错
@CrossOrigin(originPatterns = "*", allowCredentials = "true")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private KnowledgeRecommendationService recommendationService;

    @PostMapping("/ai-chat")
    public Result<ChatResponse> ask(@RequestBody ChatRequest request) {
        try {
            ChatResponse response = aiChatService.getAnswer(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/knowledge/recommend")
    public Result<List<KnowledgeRecommendationResponse>> recommend(@RequestBody KnowledgeRecommendationRequest request) {
        try {
            List<KnowledgeRecommendationResponse> recommendations =
                    recommendationService.recommendKnowledge(request.getKbId(), request.getTopK());
            return Result.success(recommendations);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}