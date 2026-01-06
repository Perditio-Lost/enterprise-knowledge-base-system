package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.repository.ReviewRepository;
import cn.edu.zjut.kbs.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
public class ReviewServiceImpl implements ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Override
    @Transactional
    public Review addReview(Integer kbId, String person, String context, LocalDate reviewDate) {
        log.info("添加评论: kbId={}, person={}", kbId, person);
        
        if (kbId == null || person == null || context == null || context.trim().isEmpty()) {
            throw new IllegalArgumentException("评论参数不完整");
        }
        
        Review review = new Review();
        review.setNum(generateReviewNum()); // 生成业务编号
        review.setKbId(kbId);
        review.setPerson(person);
        review.setContext(context.trim());
        review.setReviewDate(reviewDate != null ? reviewDate : LocalDate.now());
        
        Review saved = reviewRepository.save(review);
        log.info("评论添加成功: id={}, num={}", saved.getId(), saved.getNum());
        return saved;
    }
    
    @Override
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
    
    @Override
    @Transactional
    public Review updateReview(Integer id, String context, LocalDate reviewDate) {
        log.info("更新评论: id={}", id);
        
        if (context == null || context.trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
        
        review.setContext(context.trim());
        if (reviewDate != null) {
            review.setReviewDate(reviewDate);
        }
        Review updated = reviewRepository.save(review);
        log.info("评论更新成功: id={}", updated.getId());
        return updated;
    }
    
    @Override
    public List<Review> listReviewsByKbId(Integer kbId) {
        log.info("查询知识库评论: kbId={}", kbId);
        return reviewRepository.findByKbIdOrderByCreatedAtDesc(kbId);
    }
    
    @Override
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
    
    @Override
    public Review getReviewById(Integer id) {
        log.info("获取评论详情: id={}", id);
        return reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
    }
    
    @Override
    public Review getReviewByNum(String num) {
        log.info("根据业务编号获取评论: num={}", num);
        return reviewRepository.findByNum(num)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
    }
    
    @Override
    public long countReviews(Integer kbId) {
        return reviewRepository.countByKbId(kbId);
    }
    
    /**
     * 生成评论业务编号
     * 格式: RV + yyyyMMdd + 随机字符
     */
    private String generateReviewNum() {
        String dateStr = LocalDate.now().toString().replace("-", "");
        String randomStr = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "RV" + dateStr + randomStr;
    }
}
