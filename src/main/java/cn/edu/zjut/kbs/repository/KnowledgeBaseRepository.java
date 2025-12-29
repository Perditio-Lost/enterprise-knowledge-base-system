package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.KnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Integer> {
    List<KnowledgeBase> findByUploader(String uploader);
}