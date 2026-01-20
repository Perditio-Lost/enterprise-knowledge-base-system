package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.ViewHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;

@Repository
public interface ViewHistoryRepository extends JpaRepository<ViewHistory, ViewHistory.ViewHistoryId> {
    
    /**
     * 查询用户浏览历史
     */
    List<ViewHistory> findByUserIdOrderByViewedAtDesc(Integer userId);
    
    /**
     * 查询知识库的浏览次数
     */
    long countByKbId(Integer kbId);
    
    /**
     * 查询知识库的独立访客数（去重）
     */
    @Query("SELECT COUNT(DISTINCT v.userId) FROM ViewHistory v WHERE v.kbId = :kbId")
    long countDistinctUsersByKbId(Integer kbId);
    
    /**
     * 使用原生SQL插入浏览记录，忽略重复
     */
    @Modifying
    @Query(value = "INSERT INTO view_history (user_id, kb_id, viewed_at) " +
                   "VALUES (:userId, :kbId, :viewedAt) " +
                   "ON CONFLICT (user_id, kb_id, viewed_at) DO NOTHING", 
           nativeQuery = true)
    void insertIgnoreDuplicate(Integer userId, Integer kbId, OffsetDateTime viewedAt);
}
