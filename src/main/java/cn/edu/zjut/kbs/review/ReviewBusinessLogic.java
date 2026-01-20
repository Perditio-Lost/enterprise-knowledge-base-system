package cn.edu.zjut.kbs.review;

import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.ReviewRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * 评论核心业务逻辑
 * 所有评论相关的增删改查操作都在这里实现
 */
@Slf4j
@Component
public class ReviewBusinessLogic {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private ReviewNumGenerator numGenerator;
    
    @Autowired
    private ReviewValidator validator;
    
    /**
     * 添加评论
     */
    @Transactional
    public Review addReview(Integer kbId, String person, String content, LocalDate reviewDate) {
        log.info("添加评论: kbId={}, person={}", kbId, person);
        
        // 验证参数
        validator.validateAddParams(kbId, person, content);
        
        // 验证知识库是否存在
        if (!knowledgeBaseRepository.existsById(kbId)) {
            throw new IllegalArgumentException("知识库不存在");
        }
        
        // 创建评论
        Review review = new Review();
        review.setNum(numGenerator.generate());
        review.setKbId(kbId);
        review.setPerson(person);
        review.setContext(content.trim());
        review.setReviewDate(reviewDate != null ? reviewDate : LocalDate.now());
        
        Review saved = reviewRepository.save(review);
        log.info("评论添加成功: id={}, num={}", saved.getId(), saved.getNum());
        return saved;
    }
    
    /**
     * 更新评论
     */
    @Transactional
    public Review updateReview(Integer id, String content, LocalDate reviewDate) {
        log.info("更新评论: id={}", id);
        
        // 验证内容
        validator.validateContent(content);
        
        // 查询评论
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
        
        // 更新内容
        review.setContext(content.trim());
        if (reviewDate != null) {
            review.setReviewDate(reviewDate);
        }
        
        Review updated = reviewRepository.save(review);
        log.info("评论更新成功: id={}", updated.getId());
        return updated;
    }
    
    /**
     * 删除评论
     */
    @Transactional
    public boolean deleteReview(Integer id) {
        log.info("删除评论: id={}", id);
        
        if (!reviewRepository.existsById(id)) {
            log.warn("评论不存在: id={}", id);
            return false;
        }
        
        reviewRepository.deleteById(id);
        log.info("评论删除成功: id={}", id);
        return true;
    }
    
    /**
     * 根据ID查询评论
     */
    public Review getReviewById(Integer id) {
        log.info("获取评论详情: id={}", id);
        return reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
    }
    
    /**
     * 根据业务编号查询评论
     */
    public Review getReviewByNum(String num) {
        log.info("根据业务编号获取评论: num={}", num);
        return reviewRepository.findByNum(num)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
    }
    
    /**
     * 查询所有评论（按时间倒序）
     */
    public List<Review> getAllReviews() {
        log.info("查询所有评论");
        return reviewRepository.findAllByOrderByCreatedAtDesc();
    }
    
    /**
     * 查询某知识库的所有评论（按时间倒序）
     */
    public List<Review> listReviewsByKbId(Integer kbId) {
        log.info("查询知识库评论: kbId={}", kbId);
        return reviewRepository.findByKbIdOrderByCreatedAtDesc(kbId);
    }
    
    /**
     * 搜索评论
     */
    public List<Review> searchReviews(Integer kbId, String keyword, String searchType) {
        log.info("搜索评论: kbId={}, keyword={}, searchType={}", kbId, keyword, searchType);
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return listReviewsByKbId(kbId);
        }
        
        if ("person".equalsIgnoreCase(searchType)) {
            return reviewRepository.findByKbIdAndPersonContainingOrderByCreatedAtDesc(kbId, keyword);
        } else {
            return reviewRepository.findByKbIdAndContextContainingOrderByCreatedAtDesc(kbId, keyword);
        }
    }
    
    /**
     * 统计某知识库的评论数
     */
    public long countReviews(Integer kbId) {
        return reviewRepository.countByKbId(kbId);
    }
}
