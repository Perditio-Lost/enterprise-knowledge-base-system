package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.ChatRequest;
import cn.edu.zjut.kbs.dto.ChatResponse;

public interface AiChatService {
    ChatResponse getAnswer(ChatRequest request);
}