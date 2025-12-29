package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.VectorSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VectorSectionRepository extends JpaRepository<VectorSection, Long> {

    /**
     * 核心：向量相似度搜索
     * <=> 是 pgvector 提供的余弦距离计算符
     * CAST(:queryVector AS vector) 将传入的字符串转换为数据库向量类型
     */
    @Query(value = "SELECT * FROM vector_sections " +
            "ORDER BY vector_data <=> CAST(:queryVector AS vector) " +
            "LIMIT :topK", nativeQuery = true)
    List<VectorSection> findNearest(@Param("queryVector") String queryVector, @Param("topK") int topK);
}