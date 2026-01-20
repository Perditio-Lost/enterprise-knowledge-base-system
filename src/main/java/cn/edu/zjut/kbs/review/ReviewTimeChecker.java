package cn.edu.zjut.kbs.review;

import cn.edu.zjut.kbs.entity.Review;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;

/**
 * 评论时间检查器
 * 用于检查评论是否在可编辑时间范围内
 */
@Component
public class ReviewTimeChecker {
    
    private static final long EDIT_TIME_LIMIT_MINUTES = 3;
    
    /**
     * 检查评论是否可编辑
     */
    public boolean canEdit(Review review) {
        if (review.getCreatedAt() == null) {
            return true;
        }
        
        OffsetDateTime now = OffsetDateTime.now();
        Duration duration = Duration.between(review.getCreatedAt(), now);
        long minutesPassed = duration.toMinutes();
        
        return minutesPassed < EDIT_TIME_LIMIT_MINUTES;
    }
    
    /**
     * 获取剩余可编辑秒数
     */
    public long getRemainingSeconds(Review review) {
        if (review.getCreatedAt() == null || !canEdit(review)) {
            return 0;
        }
        
        OffsetDateTime now = OffsetDateTime.now();
        Duration duration = Duration.between(review.getCreatedAt(), now);
        long remainingSeconds = (EDIT_TIME_LIMIT_MINUTES * 60) - duration.getSeconds();
        
        return Math.max(0, remainingSeconds);
    }
    
    /**
     * 验证是否可以编辑，不可编辑则抛出异常
     */
    public void validateCanEdit(Review review) {
        if (!canEdit(review)) {
            throw new IllegalArgumentException("评论发布已超过3分钟，无法修改");
        }
    }
}
