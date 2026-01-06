package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.knowledge.KnowledgeRecommendationResponse;
import java.util.List;

/**
 * 知识点推荐服务接口
 */
public interface KnowledgeRecommendationService {
    
    /**
     * 根据当前知识点 ID 推荐相关知识点
     * @param kbId 当前知识点 ID
     * @param topK 推荐数量
     * @return 推荐的知识点列表
     */
    List<KnowledgeRecommendationResponse> recommendKnowledge(Integer kbId, Integer topK);
}
