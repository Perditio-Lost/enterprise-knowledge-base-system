package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "review")
public class Review {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(nullable = false, unique = true, length = 32)
    private String num; // 评价编号（业务唯一编号）
    
    @Column(nullable = false, length = 50)
    private String person; // 评价人，关联 account.username
    
    @Column(name = "review_date", nullable = false)
    private LocalDate reviewDate; // 评价日期
    
    @Column(columnDefinition = "text", name = "context")
    private String context; // 评价内容
    
    @Column(name = "kb_id", nullable = false)
    private Integer kbId; // 关联知识库 ID
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt; // 创建时间
    
    @PrePersist
    public void prePersist() {
        if (createdAt == null) createdAt = OffsetDateTime.now();
        if (reviewDate == null) reviewDate = LocalDate.now();
    }
}
