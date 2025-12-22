package cn.edu.zjut.kbs.dto;
import cn.edu.zjut.kbs.enums.RoleEnum;
import lombok.Data;
@Data
public class UpdatePwdRequest {
    private String username;
    private String oldPassword;
    private String newPassword;
}