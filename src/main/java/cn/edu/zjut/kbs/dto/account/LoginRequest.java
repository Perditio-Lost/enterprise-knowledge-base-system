package cn.edu.zjut.kbs.dto.account;

import cn.edu.zjut.kbs.enums.RoleEnum;
import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    private RoleEnum role;
}
