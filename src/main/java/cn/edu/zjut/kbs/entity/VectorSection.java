package cn.edu.zjut.kbs.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
@Entity
@Table(name = "vector_sections")
public class VectorSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "kb_id")
    private Long kbId;

    @Column(name = "content", columnDefinition = "text")
    private String segment;

    // ============== 修改开始 ==============

    // 1. 删除之前的 @JdbcTypeCode(SqlTypes.VECTOR)
    // 2. 加上我们刚写的转换器 @Convert
    @Column(name = "vector_data", columnDefinition = "vector(1536)")
    @Convert(converter = VectorConverter.class)
    private List<Double> embedding;

    // ============== 修改结束 ==============

    @Column(name = "chunk_index")
    private Integer chunkIndex;

    @Column(name = "create_time")
    private Date createTime;
}