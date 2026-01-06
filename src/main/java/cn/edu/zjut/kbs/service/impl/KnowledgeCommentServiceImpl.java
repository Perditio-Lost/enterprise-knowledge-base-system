package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.repository.ReviewRepository;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.service.KnowledgeCommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class KnowledgeCommentServiceImpl implements KnowledgeCommentService {
    
    private static final long EDIT_TIME_LIMIT_MINUTES = 3;
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private KnowledgeContentRepository knowledgeContentRepository;
    
    @Override
    @Transactional
    public Review addComment(Integer kbId, String username, String content) {
        log.info("添加评论: kbId={}, username={}", kbId, username);
        
        if (kbId == null || username == null || content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论参数不完整");
        }
        
        if (!knowledgeBaseRepository.existsById(kbId)) {
            throw new IllegalArgumentException("知识库不存在");
        }
        
        Review review = new Review();
        review.setNum(generateReviewNum());
        review.setKbId(kbId);
        review.setPerson(username);
        review.setContext(content.trim());
        review.setReviewDate(LocalDate.now());
        
        Review saved = reviewRepository.save(review);
        log.info("评论添加成功: id={}", saved.getId());
        return saved;
    }
    
    @Override
    @Transactional
    public Review updateComment(Integer id, String content) {
        log.info("更新评论: id={}", id);
        
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
        
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("评论不存在"));
        
        if (!canEdit(review)) {
            throw new IllegalArgumentException("评论发布已超过3分钟，无法修改");
        }
        
        review.setContext(content.trim());
        Review updated = reviewRepository.save(review);
        log.info("评论更新成功: id={}", updated.getId());
        return updated;
    }
    
    @Override
    @Transactional
    public boolean deleteComment(Integer id) {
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
    public KnowledgeWithCommentsResponse getKnowledgeWithComments(Integer kbId) {
        log.info("获取知识库及评论: kbId={}", kbId);
        
        KnowledgeBase kb = knowledgeBaseRepository.findById(kbId)
                .orElseThrow(() -> new IllegalArgumentException("知识库不存在"));
        
        KnowledgeContent kc = knowledgeContentRepository.findById(kbId).orElse(null);
        
        List<Review> reviews = reviewRepository.findByKbIdOrderByCreatedAtDesc(kbId);
        long commentCount = reviewRepository.countByKbId(kbId);
        
        List<KnowledgeWithCommentsResponse.CommentInfo> commentInfos = reviews.stream()
                .map(review -> {
                    boolean canEdit = canEdit(review);
                    long remainingSeconds = getRemainingSeconds(review);
                    return KnowledgeWithCommentsResponse.CommentInfo.fromReview(review, canEdit, remainingSeconds);
                })
                .collect(Collectors.toList());
        
        KnowledgeWithCommentsResponse response = new KnowledgeWithCommentsResponse();
        response.setKnowledgeBase(kb);
        response.setContent(kc != null ? kc.getContent() : null);
        response.setCommentCount(commentCount);
        response.setComments(commentInfos);
        
        return response;
    }
    
    private boolean canEdit(Review review) {
        if (review.getCreatedAt() == null) {
            return true;
        }
        
        OffsetDateTime now = OffsetDateTime.now();
        Duration duration = Duration.between(review.getCreatedAt(), now);
        long minutesPassed = duration.toMinutes();
        
        return minutesPassed < EDIT_TIME_LIMIT_MINUTES;
    }
    
    private long getRemainingSeconds(Review review) {
        if (review.getCreatedAt() == null || !canEdit(review)) {
            return 0;
        }
        
        OffsetDateTime now = OffsetDateTime.now();
        Duration duration = Duration.between(review.getCreatedAt(), now);
        long remainingSeconds = (EDIT_TIME_LIMIT_MINUTES * 60) - duration.getSeconds();
        
        return Math.max(0, remainingSeconds);
    }
    
    private String generateReviewNum() {
        String dateStr = LocalDate.now().toString().replace("-", "");
        String randomStr = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "RV" + dateStr + randomStr;
    }
}
