package cn.edu.zjut.kbs.dto.aichat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识来源响应对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeSourceResponse {
    private String title;
    private String uploader;
    private String content;
}
