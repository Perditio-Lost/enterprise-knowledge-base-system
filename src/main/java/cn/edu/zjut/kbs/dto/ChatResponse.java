package cn.edu.zjut.kbs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 对话响应对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ChatResponse {
    private String answer;              // AI 生成的回答
    private List<KnowledgeSourceResponse> sources; // 引用来源详情
}