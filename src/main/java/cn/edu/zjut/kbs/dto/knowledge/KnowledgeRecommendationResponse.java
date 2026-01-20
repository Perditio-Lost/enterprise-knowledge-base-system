package cn.edu.zjut.kbs.dto.knowledge;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单个推荐知识点的信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgeRecommendationResponse {
    private Integer kbId;           // 知识点ID
    private String title;           // 知识点标题
    private String keywords;        // 关键词
    private Double similarityScore; // 相似度分数 (0-1之间)
    private String uploader;        // 上传人
    private Integer views;          // 浏览量
    private Integer favorites;      // 收藏量
}
