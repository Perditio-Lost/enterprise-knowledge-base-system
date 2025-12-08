package cn.edu.zjut.kbs.entity;

import cn.edu.zjut.kbs.enums.RoleEnum;
import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "account")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(name = "pwd_hash", nullable = false)
    private String pwdHash;

    // --- 修改开始 ---
    // H2 不支持 Postgres 的自定义枚举类型 enum_role
    // 我们改用标准的 STRING 映射，数据库里会存成 VARCHAR
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private RoleEnum role;
    // --- 修改结束 ---

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
    }
}