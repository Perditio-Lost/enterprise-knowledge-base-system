package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.review.ReviewSearchRequest;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.service.ReviewManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 评论管理控制器
 * 用于管理员（root/manager）后台管理所有评论
 */
@Slf4j
@RestController
@RequestMapping("/api/review-manage")
public class ReviewManageController {
    
    @Autowired
    private ReviewManageService reviewManageService;
    
    /**
     * 获取所有评论（按时间倒序）
     */
    @GetMapping("/all")
    public Result<List<Review>> getAllReviews() {
        try {
            log.info("收到查询所有评论请求");
            List<Review> reviews = reviewManageService.getAllReviews();
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("查询所有评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取某知识库的所有评论（按时间倒序）
     */
    @GetMapping("/list")
    public Result<List<Review>> listReviews(@RequestParam Integer kbId) {
        try {
            log.info("收到查询评论列表请求: kbId={}", kbId);
            List<Review> reviews = reviewManageService.listReviewsByKbId(kbId);
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("查询评论列表失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 搜索评论
     */
    @PostMapping("/search")
    public Result<List<Review>> searchReviews(@RequestBody ReviewSearchRequest req) {
        try {
            log.info("收到搜索评论请求: kbId={}, keyword={}, searchType={}", 
                    req.getKbId(), req.getKeyword(), req.getSearchType());
            List<Review> reviews = reviewManageService.searchReviews(
                    req.getKbId(), req.getKeyword(), req.getSearchType());
            return Result.success(reviews);
        } catch (Exception e) {
            log.error("搜索评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取评论详情（按ID）
     */
    @GetMapping("/detail")
    public Result<Review> getReviewDetail(@RequestParam Integer id) {
        try {
            log.info("收到获取评论详情请求: id={}", id);
            Review review = reviewManageService.getReviewById(id);
            return Result.success(review);
        } catch (Exception e) {
            log.error("获取评论详情失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 根据业务编号获取评论详情
     */
    @GetMapping("/detail-by-num")
    public Result<Review> getReviewDetailByNum(@RequestParam String num) {
        try {
            log.info("收到根据业务编号获取评论详情请求: num={}", num);
            Review review = reviewManageService.getReviewByNum(num);
            return Result.success(review);
        } catch (Exception e) {
            log.error("获取评论详情失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 统计某知识库的评论数
     */
    @GetMapping("/count")
    public Result<Map<String, Object>> countReviews(@RequestParam Integer kbId) {
        try {
            log.info("收到统计评论数请求: kbId={}", kbId);
            long count = reviewManageService.countReviews(kbId);
            Map<String, Object> data = new HashMap<>();
            data.put("kbId", kbId);
            data.put("count", count);
            return Result.success(data);
        } catch (Exception e) {
            log.error("统计评论数失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除评论（管理员权限）
     */
    @DeleteMapping("/delete")
    public Result<String> deleteReview(@RequestParam Integer id) {
        try {
            log.info("收到管理员删除评论请求: id={}", id);
            boolean success = reviewManageService.deleteReview(id);
            return success ? Result.success("删除成功") : Result.error("评论不存在");
        } catch (Exception e) {
            log.error("删除评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
