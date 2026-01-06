package cn.edu.zjut.kbs.dto.account;

import lombok.Data;

@Data
public class UpdatePwdRequest {
    private String username;
    private String oldPassword;
    private String newPassword;
}
