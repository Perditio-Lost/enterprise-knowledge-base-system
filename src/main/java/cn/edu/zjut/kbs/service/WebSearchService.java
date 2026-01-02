package cn.edu.zjut.kbs.service;

import java.util.List;

public interface WebSearchService {
    /**
     * 根据关键词搜索网络内容
     * @param query 搜索关键词
     * @param maxResults 最大结果数
     * @return 搜索结果摘要列表
     */
    List<String> search(String query, int maxResults);
}
