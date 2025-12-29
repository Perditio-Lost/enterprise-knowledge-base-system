package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.KnowledgeContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KnowledgeContentRepository extends JpaRepository<KnowledgeContent, Integer> {
    // 这里继承 JpaRepository 后，默认支持根据 ID (即 kb_id) 查询正文
}