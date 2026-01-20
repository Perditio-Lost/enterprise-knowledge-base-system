package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.EmailCodeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/email")
public class EmailCodeController {
    
    private static final Logger log = LoggerFactory.getLogger(EmailCodeController.class);
    
    @Autowired
    private EmailCodeService emailCodeService;
    
    @PostMapping("/send-code")
    public Result<String> sendCode(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            if (email == null || email.isEmpty()) {
                return Result.error("邮箱不能为空");
            }
            
            log.info("发送验证码到邮箱: {}", email);
            emailCodeService.sendVerificationCode(email);
            log.info("验证码发送成功: {}", email);
            
            return Result.success("验证码已发送");
        } catch (Exception e) {
            log.error("发送验证码失败", e);
            return Result.error("发送失败：" + e.getMessage());
        }
    }
}
