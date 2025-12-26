package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.service.EmailCodeService;
import cn.edu.zjut.kbs.util.EmailUtil;
import cn.edu.zjut.kbs.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 邮箱验证码服务实现
 */
@Service
public class EmailCodeServiceImpl implements EmailCodeService {
    
    @Autowired
    private EmailUtil emailUtil;
    
    @Autowired
    private RedisUtil redisUtil;
    
    private static final String CODE_PREFIX = "email:code:";
    private static final int CODE_LENGTH = 6;
    private static final long CODE_EXPIRE_MINUTES = 5;
    
    @Override
    public void sendVerificationCode(String to) {
        // 生成6位随机验证码
        String code = generateCode();
        
        // 存储到 Redis，5分钟过期
        redisUtil.set(CODE_PREFIX + to, code, CODE_EXPIRE_MINUTES, TimeUnit.MINUTES);
        
        // 发送邮件
        String subject = "KBS 注册验证码";
        String text = "您的验证码是：" + code + "\n\n验证码将在 5 分钟内有效，请勿泄露给他人。\n\n如非本人操作，请忽略此邮件。";
        emailUtil.sendSimpleEmail(to, subject, text);
    }
    
    @Override
    public boolean verifyCode(String email, String code) {
        String cachedCode = redisUtil.get(CODE_PREFIX + email);
        if (cachedCode == null) {
            return false;
        }
        return !cachedCode.equals(code);
    }
    
    @Override
    public void deleteCode(String email) {
        redisUtil.delete(CODE_PREFIX + email);
    }
    
    /**
     * 生成随机验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }
}
