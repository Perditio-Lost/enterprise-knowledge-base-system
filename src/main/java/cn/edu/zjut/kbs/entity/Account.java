package cn.edu.zjut.kbs.entity;

import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.util.DBEnumUtil;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.ColumnTransformer;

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

    @Column(name = "pwd_hash", nullable = false, length = 60)
    private String pwdHash;

    // --- Role 使用枚举 ---
    @Column(name = "role", nullable = false, columnDefinition = "enum_role")
    @Convert(converter = DBEnumUtil.class)
    @ColumnTransformer(
            write = "?::enum_role",
            read = "role::text"
    )
    private RoleEnum role;

    @Column(name = "created_at", updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
    }
}
