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

    // --- Role 使用枚举 ---
    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private RoleEnum role;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
    }
}
