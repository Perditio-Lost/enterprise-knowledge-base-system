package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 连线实体（对应 lines 表）
 * 用于存储节点之间的连接关系
 */
@Entity
@Table(name = "lines")
@Data
public class Line {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "nodeup", nullable = false)
    private Integer nodeup; // 上级节点（必须是 Tag 类型）
    
    @Column(name = "nodedown", nullable = false)
    private Integer nodedown; // 下级节点
}
