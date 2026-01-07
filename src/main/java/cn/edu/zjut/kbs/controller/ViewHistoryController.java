package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.ViewHistory;
import cn.edu.zjut.kbs.service.ViewHistoryService;
import cn.edu.zjut.kbs.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 浏览历史控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/view-history")
public class ViewHistoryController {
    
    @Autowired
    private ViewHistoryService viewHistoryService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 获取用户浏览历史
     */
    @GetMapping("/list")
    public Result<List<KnowledgeBase>> getUserViewHistory(HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            log.info("获取用户浏览历史: userId={}", userId);
            
            // 获取浏览历史
            List<ViewHistory> viewHistories = viewHistoryService.getUserViewHistory(userId);
            
            // 获取知识库详情
            List<KnowledgeBase> knowledgeBases = viewHistories.stream()
                    .map(vh -> vh.getKnowledgeBase())
                    .filter(kb -> kb != null)
                    .distinct() // 去重
                    .toList();
            
            log.info("返回浏览历史: userId={}, count={}", userId, knowledgeBases.size());
            return Result.success(knowledgeBases);
        } catch (Exception e) {
            log.error("获取浏览历史失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 从Token中获取用户ID
     */
    private Integer getUserIdFromToken(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getUserIdFromToken(token);
            }
            return null;
        } catch (Exception e) {
            log.warn("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }
}
