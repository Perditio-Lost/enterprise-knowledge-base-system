package cn.edu.zjut.kbs.dto;
import cn.edu.zjut.kbs.enums.RoleEnum;
import lombok.Data;

@Data
public class LoginRequest {
    private String username;
    private String password;
    private RoleEnum role;
}
