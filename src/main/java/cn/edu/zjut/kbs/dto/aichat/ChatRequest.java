package cn.edu.zjut.kbs.dto.aichat;

import lombok.Data;

/**
 * 对话请求对象
 */
@Data
public class ChatRequest {
    private String question;
    private Boolean enableWebSearch;  // 是否启用联网搜索，默认 false
    private Boolean enableThinking;   // 是否启用深度思考，默认 false
    private Integer currentKbId;      // 当前所在的知识详情页ID，用于上下文感知
    private String searchMode;        // 搜索模式: "current" = 只搜索当前知识, "all" = 搜索所有知识, null = 智能判断
}
