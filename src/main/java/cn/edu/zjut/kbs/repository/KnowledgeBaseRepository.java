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
    
    List<KnowledgeBase> findByTitleContaining(String keyword);
    
    List<KnowledgeBase> findByKeywordsContaining(String keyword);
    
    @Query("SELECT kb FROM KnowledgeBase kb WHERE kb.title LIKE %:keyword% OR kb.keywords LIKE %:keyword%")
    List<KnowledgeBase> searchByKeyword(@Param("keyword") String keyword);
}