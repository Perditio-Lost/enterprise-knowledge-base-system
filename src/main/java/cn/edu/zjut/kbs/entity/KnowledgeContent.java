package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "knowledge_content")
public class KnowledgeContent {

    @Id
    @Column(name = "kb_id")
    private Integer kbId; // 主键且作为外键关联 knowledge_base

    @Column(nullable = false, columnDefinition = "text")
    private String content; // 实际的正文内容

    // 建立一对一关联（可选，方便直接查询元数据）
    @OneToOne
    @PrimaryKeyJoinColumn(name = "kb_id", referencedColumnName = "id")
    private KnowledgeBase metadata;
}