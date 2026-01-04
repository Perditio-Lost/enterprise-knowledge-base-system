package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "knowledge_content")
@Data
public class KnowledgeContent {
    @Id
    @Column(name = "kb_id", nullable = false) // 非空约束
    private Integer kbId; // 知识库ID
    
    @Lob
    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content; // 原始内容
    
    @Lob
    @Column(name = "content_corrected", columnDefinition = "TEXT", nullable = false)
    private String contentCorrected; // 纠错后内容
    
    @Lob
    @Column(name = "content_pinyin", columnDefinition = "TEXT")
    private String contentPinyin; // 内容拼音
    
    @Lob
    @Column(name = "content_pinyin_short", columnDefinition = "TEXT")
    private String contentPinyinShort; // 内容首字母拼音
    
    @OneToOne
    @JoinColumn(name = "kb_id", referencedColumnName = "id", insertable = false, updatable = false)
    private KnowledgeBase knowledgeBase; // 关联知识库
}