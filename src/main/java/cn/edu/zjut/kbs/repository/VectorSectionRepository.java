package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.VectorSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VectorSectionRepository extends JpaRepository<VectorSection, Long> {
    // 可以在这里增加自定义查询，例如根据 kbId 删除旧数据
    void deleteByKbId(Long kbId);
}