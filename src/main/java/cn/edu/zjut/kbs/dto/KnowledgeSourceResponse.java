package cn.edu.zjut.kbs.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识来源响应对象
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgeSourceResponse {
    private String title;    // 对应 knowledge_base.title
    private String uploader; // 对应 knowledge_base.uploader
    private String content;  // 片段正文
}