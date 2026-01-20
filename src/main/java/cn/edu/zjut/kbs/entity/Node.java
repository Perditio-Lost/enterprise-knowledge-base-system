package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

/**
 * 节点实体（对应 nodes 表）
 * 用于存储标签和节点
 */
@Entity
@Table(name = "nodes")
@Data
public class Node {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @Column(name = "text", columnDefinition = "TEXT")
    private String text; // 节点文本内容
    
    @Column(name = "type", nullable = false, length = 50)
    private String type; // 类型：Tag 或 Node
}
