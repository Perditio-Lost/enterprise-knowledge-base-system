package cn.edu.zjut.kbs.login;
import cn.edu.zjut.kbs.util.PasswordHashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PasswordValidator {
    @Autowired
    private PasswordHashUtil passwordHashUtil;

    public boolean validate(String input, String stored) {
        return passwordHashUtil.verifyPassword(input, stored);
    }
}