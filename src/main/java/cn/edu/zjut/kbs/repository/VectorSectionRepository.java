package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.VectorSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VectorSectionRepository extends JpaRepository<VectorSection, Long> {

    /**
     * 核心：向量相似度搜索（全局）
     * <=> 是 pgvector 提供的余弦距离计算符
     * CAST(:queryVector AS vector) 将传入的字符串转换为数据库向量类型
     * 注意：不查询 vector_data 字段，避免 Hibernate 映射错误
     */
    @Query(value = "SELECT id, kb_id, content, chunk_index, create_time " +
            "FROM vector_sections " +
            "ORDER BY vector_data <=> CAST(:queryVector AS vector) " +
            "LIMIT :topK", nativeQuery = true)
    List<Object[]> findNearestRaw(@Param("queryVector") String queryVector, @Param("topK") int topK);
    
    /**
     * 按知识ID搜索（只搜索指定知识的内容）
     */
    @Query(value = "SELECT id, kb_id, content, chunk_index, create_time " +
            "FROM vector_sections " +
            "WHERE kb_id = :kbId " +
            "ORDER BY vector_data <=> CAST(:queryVector AS vector) " +
            "LIMIT :topK", nativeQuery = true)
    List<Object[]> findNearestByKbId(@Param("kbId") Integer kbId, @Param("queryVector") String queryVector, @Param("topK") int topK);

    /**
     * 查询指定知识库的所有向量片段
     */
    List<VectorSection> findByKbId(Integer kbId);

    /**
     * 删除指定知识库的所有向量片段（使用原生SQL避免映射问题）
     */
    @Modifying
    @Query(value = "DELETE FROM vector_sections WHERE kb_id = :kbId", nativeQuery = true)
    int deleteByKbId(@Param("kbId") Integer kbId);

    /**
     * 根据知识库ID推荐相似知识点
     * 找出与当前知识库向量最相似的其他知识库
     * 返回结果包含：kb_id, 平均相似度分数
     */
    @Query(value = "SELECT DISTINCT v2.kb_id, " +
            "(1 - AVG(v1.vector_data <=> v2.vector_data)) as similarity " +
            "FROM vector_sections v1, vector_sections v2 " +
            "WHERE v1.kb_id = :kbId " +
            "AND v2.kb_id != :kbId " +
            "GROUP BY v2.kb_id " +
            "ORDER BY similarity DESC " +
            "LIMIT :topK", nativeQuery = true)
    List<Object[]> findSimilarKnowledgeBases(@Param("kbId") Integer kbId, @Param("topK") int topK);
}