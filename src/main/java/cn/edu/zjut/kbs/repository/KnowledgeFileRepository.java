package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.KnowledgeFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 知识库文件仓库接口
 */
@Repository
public interface KnowledgeFileRepository extends JpaRepository<KnowledgeFile, Long> {
    
    /**
     * 根据知识库 ID 查询所有关联文件
     * @param kbId 知识库 ID
     * @return 文件列表
     */
    List<KnowledgeFile> findByKbId(Integer kbId);
}
