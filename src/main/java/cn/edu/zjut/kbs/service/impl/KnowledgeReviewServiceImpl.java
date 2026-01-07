package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.knowledge.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.entity.Profile;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.repository.ProfileRepository;
import cn.edu.zjut.kbs.review.ReviewBusinessLogic;
import cn.edu.zjut.kbs.review.ReviewTimeChecker;
import cn.edu.zjut.kbs.review.ReviewPermissionChecker;
import cn.edu.zjut.kbs.service.KnowledgeReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 知识点评论服务实现
 * 用于普通用户查看知识点评论、发表评论、管理自己的评论
 */
@Slf4j
@Service
public class KnowledgeReviewServiceImpl implements KnowledgeReviewService {
    
    @Autowired
    private ReviewBusinessLogic reviewBusinessLogic;
    
    @Autowired
    private ReviewTimeChecker timeChecker;
    
    @Autowired
    private ReviewPermissionChecker permissionChecker;
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private KnowledgeContentRepository knowledgeContentRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Autowired
    private ProfileRepository profileRepository;
    
    @Override
    public KnowledgeWithCommentsResponse getKnowledgeWithComments(Integer kbId) {
        log.info("获取知识库及评论: kbId={}", kbId);
        
        // 获取知识库信息
        KnowledgeBase kb = knowledgeBaseRepository.findById(kbId)
                .orElseThrow(() -> new IllegalArgumentException("知识库不存在"));
        
        KnowledgeContent kc = knowledgeContentRepository.findById(kbId).orElse(null);
        
        // 获取评论列表
        List<Review> reviews = reviewBusinessLogic.listReviewsByKbId(kbId);
        long commentCount = reviewBusinessLogic.countReviews(kbId);
        
        // 获取当前用户名（用于判断是否可编辑）
        String currentUsername = permissionChecker.getCurrentUsername();
        
        // 获取当前用户ID
        Integer currentUserId = accountRepository.findByUsername(currentUsername)
                .map(Account::getId)
                .orElse(null);
        
        // 构建评论信息列表（包含可编辑状态和用户信息）
        List<KnowledgeWithCommentsResponse.CommentInfo> commentInfos = reviews.stream()
                .map(review -> {
                    // 只有作者本人才能编辑
                    boolean isAuthor = review.getPerson().equals(currentUsername);
                    boolean canEdit = isAuthor && timeChecker.canEdit(review);
                    long remainingSeconds = isAuthor ? timeChecker.getRemainingSeconds(review) : 0;
                    
                    // 获取评论作者的完整信息
                    Integer authorAccountId = null;
                    String authorFullName = null;
                    String authorAvatarUrl = null;
                    
                    Account authorAccount = accountRepository.findByUsername(review.getPerson()).orElse(null);
                    if (authorAccount != null) {
                        authorAccountId = authorAccount.getId();
                        Profile profile = profileRepository.findById(authorAccount.getId()).orElse(null);
                        if (profile != null) {
                            authorFullName = profile.getFullName();
                            authorAvatarUrl = profile.getAvatarUrl();
                        }
                    }
                    
                    return KnowledgeWithCommentsResponse.CommentInfo.fromReview(
                        review, 
                        authorAccountId,
                        authorFullName, 
                        authorAvatarUrl, 
                        canEdit, 
                        remainingSeconds
                    );
                })
                .collect(Collectors.toList());
        
        // 构建响应
        KnowledgeWithCommentsResponse response = new KnowledgeWithCommentsResponse();
        response.setKnowledgeBase(kb);
        response.setContent(kc != null ? kc.getContent() : null);
        response.setCommentCount(commentCount);
        response.setComments(commentInfos);
        
        return response;
    }
    
    @Override
    public Review addComment(Integer kbId, String content) {
        // 自动获取当前登录用户
        String username = permissionChecker.getCurrentUsername();
        log.info("用户 {} 为知识库 {} 添加评论", username, kbId);
        
        // 使用当前日期作为评论日期
        return reviewBusinessLogic.addReview(kbId, username, content, LocalDate.now());
    }
    
    @Override
    public Review updateComment(Integer id, String content) {
        log.info("更新评论: id={}", id);
        
        // 查询评论
        Review review = reviewBusinessLogic.getReviewById(id);
        
        // 验证是否是本人
        permissionChecker.validateIsAuthor(review);
        
        // 检查是否可以编辑（3分钟限制）
        timeChecker.validateCanEdit(review);
        
        // 更新评论
        return reviewBusinessLogic.updateReview(id, content, null);
    }
    
    @Override
    public boolean deleteComment(Integer id) {
        log.info("删除评论: id={}", id);
        
        // 查询评论
        Review review = reviewBusinessLogic.getReviewById(id);
        
        // 验证是否是本人
        permissionChecker.validateIsAuthor(review);
        
        // 删除评论
        return reviewBusinessLogic.deleteReview(id);
    }
}
