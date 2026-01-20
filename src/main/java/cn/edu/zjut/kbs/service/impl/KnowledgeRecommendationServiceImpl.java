package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.knowledge.KnowledgeRecommendationResponse;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.VectorSectionRepository;
import cn.edu.zjut.kbs.service.KnowledgeRecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 知识点推荐服务实现类
 * 基于向量相似度的知识点推荐算法
 */
@Slf4j
@Service
public class KnowledgeRecommendationServiceImpl implements KnowledgeRecommendationService {

    @Autowired
    private VectorSectionRepository vectorSectionRepository;

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @Autowired
    private cn.edu.zjut.kbs.repository.AccountRepository accountRepository;

    @Override
    public List<KnowledgeRecommendationResponse> recommendKnowledge(Integer kbId, Integer topK) {
        log.info("====> [知识点推荐] 开始为 KB_ID: {} 推荐相关知识点，推荐数量: {}", kbId, topK);
        
        List<KnowledgeRecommendationResponse> recommendations = new ArrayList<>();
        
        try {
            // 1. 验证当前知识点是否存在
            if (!knowledgeBaseRepository.existsById(kbId)) {
                log.warn("----> [知识点推荐] KB_ID: {} 不存在", kbId);
                return recommendations;
            }
            
            // 2. 基于向量相似度查询相似知识库
            List<Object[]> similarKbs = vectorSectionRepository.findSimilarKnowledgeBases(
                    kbId, topK);  // kbId 已经是 Integer类型
            
            log.info("----> [知识点推荐] 查询到 {} 个相似知识点", similarKbs.size());
            
            // 3. 构建推荐响应列表
            for (Object[] row : similarKbs) {
                try {
                    // row[0] = kb_id (BigInteger), row[1] = similarity (Double)
                    Integer recommendKbId = ((Number) row[0]).intValue();
                    double similarity = ((Number) row[1]).doubleValue();
                    
                    // 查询知识库详细信息
                    KnowledgeBase kb = knowledgeBaseRepository.findById(recommendKbId).orElse(null);
                    
                    if (kb != null) {
                        // 将相似度保留4位小数
                        BigDecimal bd = new BigDecimal(similarity);
                        Double roundedSimilarity = bd.setScale(4, RoundingMode.HALF_UP).doubleValue();
                        
                        KnowledgeRecommendationResponse response = new KnowledgeRecommendationResponse(
                                kb.getId(),
                                kb.getTitle(),
                                kb.getKeywords(),
                                roundedSimilarity,
                                accountRepository.findById(kb.getUploaderId())
                                        .map(cn.edu.zjut.kbs.entity.Account::getUsername)
                                        .orElse(null),
                                kb.getViews(),
                                kb.getFavorites()
                        );
                        
                        recommendations.add(response);
                        log.debug("----> 推荐: {} (相似度: {})", kb.getTitle(), roundedSimilarity);
                    }
                } catch (Exception e) {
                    log.error("[知识点推荐] 处理推荐结果时出错: ", e);
                }
            }
            
            log.info("====> [知识点推荐] 推荐完成，共返回 {} 个相关知识点", recommendations.size());
            
        } catch (Exception e) {
            log.error("[知识点推荐] 发生系统级错误: ", e);
        }
        
        return recommendations;
    }
}
