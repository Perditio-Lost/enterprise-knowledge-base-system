package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.ChatRequest;
import cn.edu.zjut.kbs.dto.ChatResponse;
import cn.edu.zjut.kbs.service.AiChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @PostMapping("/chat")
    public Result<ChatResponse> ask(@RequestBody ChatRequest request) {
        try {
            ChatResponse response = aiChatService.getAnswer(request);
            return Result.success(response);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}