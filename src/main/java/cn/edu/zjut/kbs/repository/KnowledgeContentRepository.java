package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.KnowledgeContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeContentRepository extends JpaRepository<KnowledgeContent, Integer> {
}