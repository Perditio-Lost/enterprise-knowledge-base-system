package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.Review;
import java.time.LocalDate;
import java.util.List;

public interface ReviewService {
    
    // 添加评论
    Review addReview(Integer kbId, String person, String context, LocalDate reviewDate);
    
    // 删除评论
    boolean deleteReview(Integer id);
    
    // 更新评论
    Review updateReview(Integer id, String context, LocalDate reviewDate);
    
    // 获取某知识库的所有评论（按时间倒序）
    List<Review> listReviewsByKbId(Integer kbId);
    
    // 搜索评论（按评价人或内容）
    List<Review> searchReviews(Integer kbId, String keyword, String searchType);
    
    // 获取评论详情
    Review getReviewById(Integer id);
    
    // 根据业务编号获取评论
    Review getReviewByNum(String num);
    
    // 统计某知识库的评论数
    long countReviews(Integer kbId);
}
