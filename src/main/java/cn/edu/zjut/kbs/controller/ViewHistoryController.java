package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeDetailRequest;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.ViewHistory;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.service.ViewHistoryService;
import cn.edu.zjut.kbs.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.stream.Collectors;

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
    
    @Autowired
    private AccountRepository accountRepository;
    
    /**
     * 获取用户浏览历史
     */
    @GetMapping("/list")
    public Result<List<KnowledgeDetailRequest>> getUserViewHistory(HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            log.info("获取用户浏览历史: userId={}", userId);
            
            // 获取浏览历史
            List<ViewHistory> viewHistories = viewHistoryService.getUserViewHistory(userId);
            
            // 转换为 DTO，包含上传者用户名
            List<KnowledgeDetailRequest> knowledgeList = viewHistories.stream()
                    .map(vh -> vh.getKnowledgeBase())
                    .filter(kb -> kb != null)
                    .distinct() // 去重
                    .map(kb -> {
                        KnowledgeDetailRequest dto = new KnowledgeDetailRequest();
                        dto.setId(kb.getId());
                        dto.setNum(kb.getNum());
                        dto.setTitle(kb.getTitle());
                        dto.setTags(kb.getTags());
                        dto.setKeywords(kb.getKeywords());
                        dto.setUploaderId(kb.getUploaderId());
                        dto.setUploadedAt(kb.getUploadedAt());
                        dto.setUpdatedAt(kb.getUpdatedAt());
                        dto.setViews(kb.getViews());
                        dto.setFavorites(kb.getFavorites());
                        
                        // 获取上传者用户名
                        if (kb.getUploaderId() != null) {
                            Account uploader = accountRepository.findById(kb.getUploaderId()).orElse(null);
                            if (uploader != null) {
                                dto.setUploader(uploader.getUsername());
                            }
                        }
                        
                        return dto;
                    })
                    .collect(Collectors.toList());
            
            log.info("返回浏览历史: userId={}, count={}", userId, knowledgeList.size());
            return Result.success(knowledgeList);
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
