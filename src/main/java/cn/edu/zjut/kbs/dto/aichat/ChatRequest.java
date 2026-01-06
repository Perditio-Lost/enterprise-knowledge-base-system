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
}
