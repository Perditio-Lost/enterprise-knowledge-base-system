package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Integer> {
    
    // 根据业务编号查询
    Optional<Review> findByNum(String num);
    
    // 检查业务编号是否存在
    boolean existsByNum(String num);
    
    // 查询所有评论，按时间倒序
    List<Review> findAllByOrderByCreatedAtDesc();
    
    // 根据知识库ID查询所有评论，按时间倒序
    List<Review> findByKbIdOrderByCreatedAtDesc(Integer kbId);
    
    // 根据评价人查询所有评论
    List<Review> findByPerson(String person);
    
    // 根据知识库ID和评价人搜索评论
    List<Review> findByKbIdAndPersonContainingOrderByCreatedAtDesc(Integer kbId, String person);
    
    // 根据知识库ID和内容搜索评论
    List<Review> findByKbIdAndContextContainingOrderByCreatedAtDesc(Integer kbId, String keyword);
    
    // 统计某知识库的评论数
    long countByKbId(Integer kbId);
}
