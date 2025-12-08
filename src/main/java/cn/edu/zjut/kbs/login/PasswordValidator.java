package cn.edu.zjut.kbs.login;
import org.springframework.stereotype.Component;

@Component
public class PasswordValidator {
    public boolean validate(String input, String stored) {
        if (input == null || stored == null) return false;
        return input.equals(stored); // 这里做简单的哈希比对
    }
}