package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.Review;
import java.util.List;

/**
 * 评论管理服务接口
 * 用于管理员（root/manager）后台管理所有评论
 */
public interface ReviewManageService {
    
    /**
     * 获取所有评论（按时间倒序）
     */
    List<Review> getAllReviews();
    
    /**
     * 获取某知识库的所有评论（按时间倒序）
     */
    List<Review> listReviewsByKbId(Integer kbId);
    
    /**
     * 搜索评论（按评价人或内容）
     */
    List<Review> searchReviews(Integer kbId, String keyword, String searchType);
    
    /**
     * 获取评论详情（按ID）
     */
    Review getReviewById(Integer id);
    
    /**
     * 根据业务编号获取评论
     */
    Review getReviewByNum(String num);
    
    /**
     * 统计某知识库的评论数
     */
    long countReviews(Integer kbId);
    
    /**
     * 删除评论（管理员权限，无需验证作者）
     */
    boolean deleteReview(Integer id);
}
