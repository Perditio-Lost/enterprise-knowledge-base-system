package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户收藏知识实体
 */
@Entity
@Table(name = "favorite")
@Data
@NoArgsConstructor
@AllArgsConstructor
@IdClass(Favorite.FavoriteId.class)
public class Favorite {
    
    @Id
    @Column(name = "user_id", nullable = false)
    private Integer userId;
    
    @Id
    @Column(name = "kb_id", nullable = false)
    private Integer kbId;
    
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
    public static class FavoriteId implements Serializable {
        private Integer userId;
        private Integer kbId;
    }
}
