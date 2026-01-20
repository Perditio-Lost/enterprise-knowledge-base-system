package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Favorite.FavoriteId> {
    
    /**
     * 查询用户是否收藏了某个知识库
     */
    Optional<Favorite> findByUserIdAndKbId(Integer userId, Integer kbId);
    
    /**
     * 查询用户收藏的所有知识库
     */
    List<Favorite> findByUserId(Integer userId);
    
    /**
     * 查询知识库被收藏的次数
     */
    long countByKbId(Integer kbId);
    
    /**
     * 删除用户对知识库的收藏
     */
    @Modifying
    @Transactional
    void deleteByUserIdAndKbId(Integer userId, Integer kbId);
    
    /**
     * 检查用户是否收藏了知识库
     */
    boolean existsByUserIdAndKbId(Integer userId, Integer kbId);
}
