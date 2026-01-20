package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.Favorite;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.repository.FavoriteRepository;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.service.FavoriteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class FavoriteServiceImpl implements FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Override
    @Transactional
    public void addFavorite(Integer userId, Integer kbId) {
        log.info("添加收藏: userId={}, kbId={}", userId, kbId);
        
        // 检查是否已经收藏
        boolean exists = favoriteRepository.existsByUserIdAndKbId(userId, kbId);
        if (exists) {
            log.warn("用户已收藏该知识库: userId={}, kbId={}", userId, kbId);
            throw new IllegalStateException("已经收藏过该知识库");
        }
        
        // 创建收藏记录
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setKbId(kbId);
        favoriteRepository.save(favorite);
        
        log.info("收藏成功: userId={}, kbId={}, 当前收藏数={}", userId, kbId, getFavoriteCount(kbId));
    }
    
    @Override
    @Transactional
    public void removeFavorite(Integer userId, Integer kbId) {
        log.info("取消收藏: userId={}, kbId={}", userId, kbId);
        
        // 检查是否已经收藏
        boolean exists = favoriteRepository.existsByUserIdAndKbId(userId, kbId);
        if (!exists) {
            log.warn("用户未收藏该知识库: userId={}, kbId={}", userId, kbId);
            throw new IllegalStateException("未收藏该知识库");
        }
        
        // 删除收藏记录
        favoriteRepository.deleteByUserIdAndKbId(userId, kbId);
        
        log.info("取消收藏成功: userId={}, kbId={}, 当前收藏数={}", userId, kbId, getFavoriteCount(kbId));
    }
    
    @Override
    public boolean isFavorited(Integer userId, Integer kbId) {
        return favoriteRepository.existsByUserIdAndKbId(userId, kbId);
    }
    
    @Override
    public List<Favorite> getUserFavorites(Integer userId) {
        return favoriteRepository.findByUserId(userId);
    }
    
    @Override
    public long getFavoriteCount(Integer kbId) {
        return favoriteRepository.countByKbId(kbId);
    }
}
