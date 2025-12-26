package cn.edu.zjut.kbs.service;

/**
 * 邮箱验证码服务接口
 */
public interface EmailCodeService {
    
    /**
     * 发送验证码
     */
    void sendVerificationCode(String to);
    
    /**
     * 验证验证码
     */
    boolean verifyCode(String email, String code);
    
    /**
     * 删除验证码（验证成功后）
     */
    void deleteCode(String email);
}
