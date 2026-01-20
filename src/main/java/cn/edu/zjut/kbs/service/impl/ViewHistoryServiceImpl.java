package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.ViewHistory;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.ViewHistoryRepository;
import cn.edu.zjut.kbs.service.ViewHistoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Slf4j
@Service
public class ViewHistoryServiceImpl implements ViewHistoryService {
    
    @Autowired
    private ViewHistoryRepository viewHistoryRepository;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Override
    @Transactional
    public void recordView(Integer userId, Integer kbId) {
        log.info("记录浏览历史: userId={}, kbId={}", userId, kbId);
        
        try {
            // 使用原生SQL插入，忽略重复
            OffsetDateTime now = OffsetDateTime.now();
            viewHistoryRepository.insertIgnoreDuplicate(userId, kbId, now);
            
            // 更新知识库的浏览量
            KnowledgeBase kb = knowledgeBaseRepository.findById(kbId)
                    .orElseThrow(() -> new IllegalArgumentException("知识库不存在"));
            kb.setViews((kb.getViews() == null ? 0 : kb.getViews()) + 1);
            knowledgeBaseRepository.save(kb);
            
            log.info("浏览记录保存成功: userId={}, kbId={}", userId, kbId);
        } catch (Exception e) {
            log.error("记录浏览历史失败: userId={}, kbId={}, error={}", userId, kbId, e.getMessage(), e);
            // 不抛出异常，避免影响主流程
        }
    }
    
    @Override
    public List<ViewHistory> getUserViewHistory(Integer userId) {
        return viewHistoryRepository.findByUserIdOrderByViewedAtDesc(userId);
    }
    
    @Override
    public long getViewCount(Integer kbId) {
        return viewHistoryRepository.countByKbId(kbId);
    }
    
    @Override
    public long getUniqueViewCount(Integer kbId) {
        return viewHistoryRepository.countDistinctUsersByKbId(kbId);
    }
}
