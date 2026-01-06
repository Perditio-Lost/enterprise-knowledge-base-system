package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.dto.ReviewRequest;
import cn.edu.zjut.kbs.dto.ReviewUpdateRequest;
import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.service.KnowledgeCommentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/knowledge-comment")
public class KnowledgeCommentController {
    
    @Autowired
    private KnowledgeCommentService knowledgeCommentService;
    
    @PostMapping("/add")
    public Result<Review> addComment(@RequestBody ReviewRequest req) {
        try {
            log.info("收到添加评论请求: kbId={}, person={}", req.getKbId(), req.getPerson());
            Review review = knowledgeCommentService.addComment(req.getKbId(), req.getPerson(), req.getContext());
            return Result.success(review);
        } catch (Exception e) {
            log.error("添加评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    @PutMapping("/update")
    public Result<Review> updateComment(@RequestBody ReviewUpdateRequest req) {
        try {
            log.info("收到更新评论请求: id={}", req.getId());
            Review review = knowledgeCommentService.updateComment(req.getId(), req.getContext());
            return Result.success(review);
        } catch (Exception e) {
            log.error("更新评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    @DeleteMapping("/delete")
    public Result<String> deleteComment(@RequestParam Integer id) {
        try {
            log.info("收到删除评论请求: id={}", id);
            boolean success = knowledgeCommentService.deleteComment(id);
            return success ? Result.success("删除成功") : Result.error("评论不存在");
        } catch (Exception e) {
            log.error("删除评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/knowledge/{kbId}")
    public Result<KnowledgeWithCommentsResponse> getKnowledgeWithComments(@PathVariable Integer kbId) {
        try {
            log.info("收到获取知识库及评论请求: kbId={}", kbId);
            KnowledgeWithCommentsResponse response = knowledgeCommentService.getKnowledgeWithComments(kbId);
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取知识库及评论失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
