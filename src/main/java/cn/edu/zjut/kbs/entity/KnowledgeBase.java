package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.OffsetDateTime;

@Entity
@Table(name = "knowledge_base")
@Data
public class KnowledgeBase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "num", nullable = false, unique = true)
    private String num; // 知识库编号
    
    @Column(name = "title", nullable = false)
    private String title; // 知识库标题
    
    @Column(name = "keywords", columnDefinition = "TEXT")
    private String keywords; // 关键字
    
    @Column(name = "uploader", length = 50, columnDefinition = "VARCHAR(50) REFERENCES account(username)")
    private String uploader; // 上传者用户名，关联到account表的username字段
    
    @Column(name = "uploaded_at", nullable = false)
    private OffsetDateTime uploadedAt; // 上传时间
    
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt; // 更新时间
    
    @Column(name = "views")
    private Integer views = 0; // 浏览次数
    
    @Column(name = "favorites")
    private Integer favorites = 0; // 收藏次数
}