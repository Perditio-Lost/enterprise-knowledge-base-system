package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.aichat.ChatRequest;
import cn.edu.zjut.kbs.dto.aichat.ChatResponse;

public interface AiChatService {
    ChatResponse getAnswer(ChatRequest request);
}