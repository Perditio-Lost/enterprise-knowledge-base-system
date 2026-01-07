package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.KnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Integer> {

    Optional<KnowledgeBase> findByNum(String num);
    
    Optional<KnowledgeBase> findByTitle(String title);

    List<KnowledgeBase> findByTitleContaining(String keyword);

    List<KnowledgeBase> findByKeywordsContaining(String keyword);

    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.title LIKE %:keyword% OR kb.keywords LIKE %:keyword%")
    List<KnowledgeBase> searchByKeyword(@Param("keyword") String keyword);

    // Tags 数组查询：包含指定标签（支持 PostgreSQL 数组操作符 @>）
    @Query(value = "SELECT * FROM knowledge_base WHERE tags @> ARRAY[:tag]::TEXT[]", nativeQuery = true)
    List<KnowledgeBase> findByTagsContaining(@Param("tag") String tag);

    // Tags 数组查询：包含任意一个标签（支持 PostgreSQL 数组操作符 &&）
    @Query(value = "SELECT * FROM knowledge_base WHERE tags && ARRAY[:tags]::TEXT[]", nativeQuery = true)
    List<KnowledgeBase> findByTagsOverlap(@Param("tags") String[] tags);

    // Tags 数组查询：精确匹配所有标签
    @Query(value = "SELECT * FROM knowledge_base WHERE tags @> ARRAY[:tags]::TEXT[] AND tags <@ ARRAY[:tags]::TEXT[]", nativeQuery = true)
    List<KnowledgeBase> findByTagsExactMatch(@Param("tags") String[] tags);
}