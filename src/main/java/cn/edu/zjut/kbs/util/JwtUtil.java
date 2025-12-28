package cn.edu.zjut.kbs.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 * 用于生成和验证 JSON Web Token
 */
@Component
public class JwtUtil {

    // 从配置文件读取密钥字符串
    @Value("${jwt.secret-key}")
    private String secretKeyString;
    
    // 从配置文件读取 Token 有效期（毫秒）
    @Value("${jwt.expiration-time}")
    private long expirationTime;
    
    /**
     * 获取签名密钥
     */
    private SecretKey getSigningKey() {
        // 使用配置的密钥字符串生成 Key
        byte[] keyBytes = secretKeyString.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 Token
     * @param username 用户名
     * @param role 用户角色
     * @param userId 用户ID
     * @param email 邮箱
     * @param avatarUrl 头像URL
     * @param fullName 全名
     * @param birthday 生日
     * @return JWT Token
     */
    public String generateToken(String username, String role, Integer userId, 
                                String email, String avatarUrl, String fullName, String birthday) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("username", username);
        claims.put("role", role);
        claims.put("userId", userId);
        claims.put("email", email != null ? email : "");
        claims.put("avatarUrl", avatarUrl != null ? avatarUrl : "");
        claims.put("fullName", fullName != null ? fullName : "");
        claims.put("birthday", birthday != null ? birthday : "");
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 从 Token 中获取用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    /**
     * 从 Token 中获取角色
     */
    public String getRoleFromToken(String token) {
        return (String) getClaimsFromToken(token).get("role");
    }

    /**
     * 从 Token 中获取用户ID
     */
    public Integer getUserIdFromToken(String token) {
        return (Integer) getClaimsFromToken(token).get("userId");
    }

    /**
     * 从 Token 中获取邮箱
     */
    public String getEmailFromToken(String token) {
        return (String) getClaimsFromToken(token).get("email");
    }

    /**
     * 从 Token 中获取头像URL
     */
    public String getAvatarUrlFromToken(String token) {
        return (String) getClaimsFromToken(token).get("avatarUrl");
    }

    /**
     * 从 Token 中获取全名
     */
    public String getFullNameFromToken(String token) {
        return (String) getClaimsFromToken(token).get("fullName");
    }

    /**
     * 从 Token 中获取生日
     */
    public String getBirthdayFromToken(String token) {
        return (String) getClaimsFromToken(token).get("birthday");
    }

    /**
     * 验证 Token 是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = getClaimsFromToken(token);
            return !isTokenExpired(claims);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 检查 Token 是否过期
     */
    private boolean isTokenExpired(Claims claims) {
        return claims.getExpiration().before(new Date());
    }

    /**
     * 从 Token 中解析 Claims
     */
    private Claims getClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
