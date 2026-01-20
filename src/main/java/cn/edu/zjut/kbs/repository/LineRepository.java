package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.Line;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineRepository extends JpaRepository<Line, Integer> {
    
    /**
     * 根据上级节点ID查找所有下级连线
     */
    List<Line> findByNodeup(Integer nodeup);
    
    /**
     * 根据下级节点ID查找所有上级连线
     */
    List<Line> findByNodedown(Integer nodedown);
    
    /**
     * 删除指定上级节点的所有连线
     */
    @Modifying
    @Query("DELETE FROM Line l WHERE l.nodeup = :nodeup")
    void deleteByNodeup(@Param("nodeup") Integer nodeup);
    
    /**
     * 删除指定下级节点的所有连线
     */
    @Modifying
    @Query("DELETE FROM Line l WHERE l.nodedown = :nodedown")
    void deleteByNodedown(@Param("nodedown") Integer nodedown);
}
