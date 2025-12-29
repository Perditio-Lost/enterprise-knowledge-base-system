package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
@Entity
@Table(name = "knowledge_base")
public class KnowledgeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id; // 主键

    @Column(nullable = false, unique = true)
    private String num; // 业务编号

    @Column(nullable = false, columnDefinition = "text")
    private String title; // 标题

    @Column(columnDefinition = "text")
    private String keywords; // 关键字

    @Column(length = 50)
    private String uploader; // 上传人 (关联 account.username)

    @Column(name = "uploaded_at", nullable = false, updatable = false)
    private OffsetDateTime uploadedAt; // 上传时间

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt; // 更新时间

    private Integer views = 0; // 浏览量

    private Integer favorites = 0; // 收藏量
}