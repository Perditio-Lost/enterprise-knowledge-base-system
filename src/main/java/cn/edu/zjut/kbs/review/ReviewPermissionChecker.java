package cn.edu.zjut.kbs.review;

import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 评论权限检查器
 */
@Slf4j
@Component
public class ReviewPermissionChecker {
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 从请求中获取当前用户信息
     */
    private UserInfo getCurrentUser() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String bearerToken = request.getHeader("Authorization");
        
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            throw new IllegalArgumentException("未登录或token无效");
        }
        
        String token = bearerToken.substring(7);
        
        if (!jwtUtil.validateToken(token)) {
            throw new IllegalArgumentException("token已过期");
        }
        
        String username = jwtUtil.getUsernameFromToken(token);
        String roleStr = jwtUtil.getRoleFromToken(token);
        RoleEnum role = RoleEnum.valueOf(roleStr.toLowerCase());
        
        return new UserInfo(username, role);
    }
    
    /**
     * 检查是否是评论的作者本人
     */
    public void validateIsAuthor(Review review) {
        UserInfo currentUser = getCurrentUser();
        
        if (!review.getPerson().equals(currentUser.getUsername())) {
            throw new IllegalArgumentException("无权操作他人的评论");
        }
    }
    
    /**
     * 检查是否有管理员权限
     */
    public void validateIsAdmin() {
        UserInfo currentUser = getCurrentUser();
        
        if (currentUser.getRole() != RoleEnum.root && currentUser.getRole() != RoleEnum.manager) {
            throw new IllegalArgumentException("需要管理员权限");
        }
    }
    
    /**
     * 获取当前用户名
     */
    public String getCurrentUsername() {
        return getCurrentUser().getUsername();
    }
    
    /**
     * 用户信息内部类
     */
    private static class UserInfo {
        private final String username;
        private final RoleEnum role;
        
        public UserInfo(String username, RoleEnum role) {
            this.username = username;
            this.role = role;
        }
        
        public String getUsername() {
            return username;
        }
        
        public RoleEnum getRole() {
            return role;
        }
    }
}
