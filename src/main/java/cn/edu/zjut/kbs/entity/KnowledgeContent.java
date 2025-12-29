package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "knowledge_content")
@Data
public class KnowledgeContent {
    @Id
    @Column(name = "kb_id")
    private Integer kbId; // 知识库ID，作为主键和外键
    
    @Column(name = "file_url")
    private String fileUrl; // 文件URL
    
    @Lob
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content; // 内容
    
    @OneToOne
    @JoinColumn(name = "kb_id", referencedColumnName = "id", insertable = false, updatable = false)
    private KnowledgeBase knowledgeBase; // 关联知识库
}