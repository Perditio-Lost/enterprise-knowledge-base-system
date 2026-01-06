package cn.edu.zjut.kbs.dto.knowledge;

import lombok.Data;

/**
 * 知识点推荐请求对象
 */
@Data
public class KnowledgeRecommendationRequest {
    private Integer kbId;      // 当前知识点ID
    private Integer topK = 5;  // 推荐数量，默认5个
}
