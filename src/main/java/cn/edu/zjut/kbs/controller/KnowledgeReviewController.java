package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.service.KnowledgeReviewService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 知识点评论控制器
 * 用于普通用户查看知识点评论、发表评论、管理自己的评论
 */
@Slf4j
@RestController
@RequestMapping("/api/knowledge-review")
public class KnowledgeReviewController {
    
    @Autowired
    private KnowledgeReviewService knowledgeReviewService;
    
    /**
     * 获取知识点及其所有评论
     */
    @GetMapping("/knowledge/{kbId}")
    public Result<KnowledgeWithCommentsResponse> getKnowledgeWithComments(@PathVariable Integer kbId) {
        try {
            log.info("收到获取知识库及评论请求: kbId={}", kbId);
            KnowledgeWithCommentsResponse response = knowledgeReviewService.getKnowledgeWithComments(kbId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取知识库及评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 添加评论（自动获取当前用户）
     */
    @PostMapping("/add")
    public Result<Review> addComment(@RequestBody Map<String, Object> request) {
        try {
            Integer kbId = (Integer) request.get("kbId");
            String content = (String) request.get("content");
            
            log.info("收到添加评论请求: kbId={}", kbId);
            Review review = knowledgeReviewService.addComment(kbId, content);
            return Result.success(review);
        } catch (Exception e) {
            log.error("添加评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 更新评论（需验证是本人且在3分钟内）
     */
    @PutMapping("/update")
    public Result<Review> updateComment(@RequestBody Map<String, Object> request) {
        try {
            Integer id = (Integer) request.get("id");
            String content = (String) request.get("content");
            
            log.info("收到更新评论请求: id={}", id);
            Review review = knowledgeReviewService.updateComment(id, content);
            return Result.success(review);
        } catch (Exception e) {
            log.error("更新评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 删除评论（需验证是本人）
     */
    @DeleteMapping("/delete")
    public Result<String> deleteComment(@RequestParam Integer id) {
        try {
            log.info("收到删除评论请求: id={}", id);
            boolean success = knowledgeReviewService.deleteComment(id);
            return success ? Result.success("删除成功") : Result.error("评论不存在");
        } catch (Exception e) {
            log.error("删除评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
