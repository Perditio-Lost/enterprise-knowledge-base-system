package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.ViewHistory;

import java.util.List;

public interface ViewHistoryService {
    
    /**
     * 记录浏览历史
     */
    void recordView(Integer userId, Integer kbId);
    
    /**
     * 获取用户浏览历史
     */
    List<ViewHistory> getUserViewHistory(Integer userId);
    
    /**
     * 获取知识库的浏览次数
     */
    long getViewCount(Integer kbId);
    
    /**
     * 获取知识库的独立访客数
     */
    long getUniqueViewCount(Integer kbId);
}
