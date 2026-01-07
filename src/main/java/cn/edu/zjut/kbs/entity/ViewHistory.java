package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 用户浏览记录实体
 */
@Entity
@Table(name = "view_history")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(ViewHistory.ViewHistoryId.class)
public class ViewHistory {
    
    @Id
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Id
    @Column(name = "kb_id", nullable = false)
    private Integer kbId;
    
    @Id
    @Column(name = "viewed_at", nullable = false)
    private OffsetDateTime viewedAt;
    
    @ManyToOne
    @JoinColumn(name = "user_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Account user;
    
    @ManyToOne
    @JoinColumn(name = "kb_id", referencedColumnName = "id", insertable = false, updatable = false)
    private KnowledgeBase knowledgeBase;
    
    /**
     * 复合主键类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ViewHistoryId implements Serializable {
        private Integer userId;
        private Integer kbId;
        private OffsetDateTime viewedAt;
    }
}
