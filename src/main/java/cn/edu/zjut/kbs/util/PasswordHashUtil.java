package cn.edu.zjut.kbs.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 密码哈希工具类
 * 使用 BCrypt 算法进行密码加密和验证
 */
@Component
public class PasswordHashUtil {

    private static final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 对明文密码进行哈希加密
     * @param rawPassword 明文密码
     * @return 加密后的哈希值
     */
    public String hashPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        return encoder.encode(rawPassword);
    }

    /**
     * 验证密码是否匹配
     * @param rawPassword 明文密码
     * @param hashedPassword 数据库中存储的哈希密码
     * @return 如果匹配返回 true，否则返回 false
     */
    public boolean verifyPassword(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) {
            return false;
        }
        return encoder.matches(rawPassword, hashedPassword);
    }

    /**
     * 检查密码强度是否符合要求
     * @param password 待检查的密码
     * @return 如果符合要求返回 true
     */
    public boolean isPasswordStrong(String password) {
        if (password == null || password.length() < 6) {
            return false;
        }
        // 可以根据需要添加更多复杂度要求
        // 例如：包含大小写字母、数字、特殊字符等
        return true;
    }
}
