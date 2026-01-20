package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

/**
 * 知识库向量片段实体
 */
@Data
@Entity
@Table(name = "vector_sections")
public class VectorSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** 知识库 ID */
    @Column(name = "kb_id", nullable = false)
    private Integer kbId;

    /** 文本片段 */
    @Column(name = "content", columnDefinition = "text", nullable = false)
    private String segment;

    /** 向量 embedding - 使用 float[] 数组，Hibernate 自动映射为 PostgreSQL vector 类型 */
    @Lob
    @Column(name = "vector_data", columnDefinition = "vector(1536)", nullable = false)
    private float[] embedding;

    /** 文本片段索引，用于分片排序 */
    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

    /** 创建时间 - 使用 Instant 类型匹配 PostgreSQL TIMESTAMPTZ */
    @Column(name = "create_time", nullable = false)
    private Instant createTime;
}
