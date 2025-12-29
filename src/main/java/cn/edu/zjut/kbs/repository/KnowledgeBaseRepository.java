package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.KnowledgeBase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Integer> {
    // 根据业务编号查找
    Optional<KnowledgeBase> findByNum(String num);
}