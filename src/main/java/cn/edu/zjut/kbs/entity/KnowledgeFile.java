package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 知识库关联文件实体类
 * 用于存储知识库相关的文件URL
 */
@Entity
@Table(name = "knowledge_file")
@Data
public class KnowledgeFile {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "kb_id", nullable = false)
    private Integer kbId; // 知识库 ID
    
    @Column(name = "file_url", nullable = false, columnDefinition = "TEXT")
    private String fileUrl; // 文件 URL
    
    @ManyToOne
    @JoinColumn(name = "kb_id", referencedColumnName = "id", insertable = false, updatable = false)
    private KnowledgeBase knowledgeBase; // 关联知识库
}
