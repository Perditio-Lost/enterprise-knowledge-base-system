package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.ReviewRequest;
import cn.edu.zjut.kbs.dto.ReviewSearchRequest;
import cn.edu.zjut.kbs.dto.ReviewUpdateRequest;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.service.ReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/review")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    /**
     * 添加评论
     */
    @PostMapping("/add")
    public Result<Review> addReview(@RequestBody ReviewRequest req) {
        try {
            log.info("收到添加评论请求: kbId={}, person={}", req.getKbId(), req.getPerson());
            Review review = reviewService.addReview(req.getKbId(), req.getPerson(), req.getContext(), req.getReviewDate());
            return Result.success(review);
        } catch (Exception e) {
            log.error("添加评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除评论
     */
    @DeleteMapping("/delete")
    public Result<String> deleteReview(@RequestParam Integer id) {
        try {
            log.info("收到删除评论请求: id={}", id);
            boolean success = reviewService.deleteReview(id);
            return success ? Result.success("删除成功") : Result.error("评论不存在");
        } catch (Exception e) {
            log.error("删除评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新评论
     */
    @PutMapping("/update")
    public Result<Review> updateReview(@RequestBody ReviewUpdateRequest req) {
        try {
            log.info("收到更新评论请求: id={}", req.getId());
            Review review = reviewService.updateReview(req.getId(), req.getContext(), req.getReviewDate());
            return Result.success(review);
        } catch (Exception e) {
            log.error("更新评论失败: {}", e.getMessage(), e);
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
            List<Review> reviews = reviewService.listReviewsByKbId(kbId);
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
            List<Review> reviews = reviewService.searchReviews(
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
            Review review = reviewService.getReviewById(id);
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
            Review review = reviewService.getReviewByNum(num);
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
            long count = reviewService.countReviews(kbId);
            Map<String, Object> data = new HashMap<>();
            data.put("kbId", kbId);
            data.put("count", count);
            return Result.success(data);
        } catch (Exception e) {
            log.error("统计评论数失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
