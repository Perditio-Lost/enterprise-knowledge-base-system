package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.favorite.FavoriteRequest;
import cn.edu.zjut.kbs.dto.favorite.FavoriteStatusResponse;
import cn.edu.zjut.kbs.entity.Favorite;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.service.FavoriteService;
import cn.edu.zjut.kbs.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 收藏控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/favorite")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 添加收藏
     */
    @PostMapping("/add")
    public Result<Void> addFavorite(@RequestBody FavoriteRequest request, HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            log.info("添加收藏请求: userId={}, kbId={}", userId, request.getKbId());
            
            if (userId == null) {
                return Result.error("未登录");
            }
            
            favoriteService.addFavorite(userId, request.getKbId());
            log.info("添加收藏成功: userId={}, kbId={}", userId, request.getKbId());
            return Result.success(null, "收藏成功");
        } catch (Exception e) {
            log.error("添加收藏失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 取消收藏
     */
    @PostMapping("/remove")
    public Result<Void> removeFavorite(@RequestBody FavoriteRequest request, HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            log.info("取消收藏请求: userId={}, kbId={}", userId, request.getKbId());
            
            if (userId == null) {
                return Result.error("未登录");
            }
            
            favoriteService.removeFavorite(userId, request.getKbId());
            log.info("取消收藏成功: userId={}, kbId={}", userId, request.getKbId());
            return Result.success(null, "取消收藏成功");
        } catch (Exception e) {
            log.error("取消收藏失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取收藏状态
     */
    @GetMapping("/status/{kbId}")
    public Result<FavoriteStatusResponse> getFavoriteStatus(@PathVariable Integer kbId, HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            log.info("获取收藏状态: kbId={}, userId={}", kbId, userId);
            
            FavoriteStatusResponse response = new FavoriteStatusResponse();
            long favoriteCount = favoriteService.getFavoriteCount(kbId);
            response.setFavoriteCount(favoriteCount);
            
            boolean isFavorited = false;
            if (userId != null) {
                isFavorited = favoriteService.isFavorited(userId, kbId);
                response.setFavorited(isFavorited);
            } else {
                response.setFavorited(false);
            }
            
            log.info("收藏状态返回: kbId={}, userId={}, isFavorited={}, favoriteCount={}", 
                    kbId, userId, isFavorited, favoriteCount);
            
            return Result.success(response);
        } catch (Exception e) {
            log.error("获取收藏状态失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 获取用户收藏列表
     */
    @GetMapping("/list")
    public Result<List<KnowledgeBase>> getUserFavorites(HttpServletRequest httpRequest) {
        try {
            Integer userId = getUserIdFromToken(httpRequest);
            if (userId == null) {
                return Result.error("未登录");
            }
                
            log.info("获取用户收藏列表: userId={}", userId);
                
            // 获取收藏列表
            List<Favorite> favorites = favoriteService.getUserFavorites(userId);
                
            // 获取知识库详情
            List<KnowledgeBase> knowledgeBases = favorites.stream()
                    .map(f -> f.getKnowledgeBase())
                    .filter(kb -> kb != null)
                    .toList();
                
            log.info("返回收藏列表: userId={}, count={}", userId, knowledgeBases.size());
            return Result.success(knowledgeBases);
        } catch (Exception e) {
            log.error("获取收藏列表失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
        
    /**
     * 从 Token 中获取用户 ID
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
