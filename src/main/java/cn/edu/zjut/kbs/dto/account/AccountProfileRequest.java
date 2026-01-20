package cn.edu.zjut.kbs.dto.account;

import cn.edu.zjut.kbs.enums.RoleEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;

/**
 * 账户及其 Profile 信息 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountProfileRequest {
    // Account 信息
    private Integer id;
    private String username;
    private RoleEnum role;
    private OffsetDateTime createdAt;
    
    // Profile 信息
    private String email;
    private String avatarUrl;
    private String fullName;
    private LocalDate birthday;
}
