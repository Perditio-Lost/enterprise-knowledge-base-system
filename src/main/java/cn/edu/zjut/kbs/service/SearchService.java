package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.SearchResult;
import java.util.List;

public interface SearchService {
    /**
     * 基础搜索
     * @param query 查询字符串
     * @return 搜索结果列表
     */
    List<SearchResult> search(String query);

    /**
     * 高级搜索
     * @param query 查询字符串
     * @param tags 标签筛选
     * @param dateRange 日期范围筛选
     * @return 搜索结果列表
     */
    List<SearchResult> advancedSearch(String query, String tags, String dateRange);
    
    /**
     * 重建搜索索引
     */
    void rebuildIndex();
    
    /**
     * 仅按标签搜索
     * @param tags 标签
     * @return 搜索结果列表
     */
    List<SearchResult> searchByTags(String tags);
}