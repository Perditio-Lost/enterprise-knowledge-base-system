package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.review.ReviewBusinessLogic;
import cn.edu.zjut.kbs.review.ReviewPermissionChecker;
import cn.edu.zjut.kbs.service.ReviewManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 评论管理服务实现
 * 用于管理员（root/manager）后台管理所有评论
 */
@Slf4j
@Service
public class ReviewManageServiceImpl implements ReviewManageService {
    
    @Autowired
    private ReviewBusinessLogic reviewBusinessLogic;
    
    @Autowired
    private ReviewPermissionChecker permissionChecker;
    
    @Override
    public List<Review> getAllReviews() {
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        return reviewBusinessLogic.getAllReviews();
    }
    
    @Override
    public List<Review> listReviewsByKbId(Integer kbId) {
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        return reviewBusinessLogic.listReviewsByKbId(kbId);
    }
    
    @Override
    public List<Review> searchReviews(Integer kbId, String keyword, String searchType) {
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        return reviewBusinessLogic.searchReviews(kbId, keyword, searchType);
    }
    
    @Override
    public Review getReviewById(Integer id) {
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        return reviewBusinessLogic.getReviewById(id);
    }
    
    @Override
    public Review getReviewByNum(String num) {
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        return reviewBusinessLogic.getReviewByNum(num);
    }
    
    @Override
    public long countReviews(Integer kbId) {
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        return reviewBusinessLogic.countReviews(kbId);
    }
    
    @Override
    public boolean deleteReview(Integer id) {
        log.info("管理员删除评论: id={}", id);
        
        // 验证管理员权限
        permissionChecker.validateIsAdmin();
        
        // 管理员删除无需验证作者
        return reviewBusinessLogic.deleteReview(id);
    }
}
