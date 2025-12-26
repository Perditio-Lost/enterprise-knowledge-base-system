package cn.edu.zjut.kbs.dto;
import lombok.Data;

@Data
public class UpdatePwdRequest {
    private String username;
    private String oldPassword;
    private String newPassword;
}