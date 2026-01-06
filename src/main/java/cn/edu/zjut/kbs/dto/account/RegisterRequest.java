package cn.edu.zjut.kbs.dto.account;

import cn.edu.zjut.kbs.enums.RoleEnum;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private RoleEnum role;
    private String email;
    private String code;  // 验证码
}
