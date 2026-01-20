package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.Favorite;

import java.util.List;

public interface FavoriteService {
    
    /**
     * 添加收藏
     */
    void addFavorite(Integer userId, Integer kbId);
    
    /**
     * 取消收藏
     */
    void removeFavorite(Integer userId, Integer kbId);
    
    /**
     * 检查是否已收藏
     */
    boolean isFavorited(Integer userId, Integer kbId);
    
    /**
     * 获取用户的收藏列表
     */
    List<Favorite> getUserFavorites(Integer userId);
    
    /**
     * 获取知识库的收藏数
     */
    long getFavoriteCount(Integer kbId);
}
