package cn.edu.zjut.kbs.repository;

import cn.edu.zjut.kbs.entity.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NodeRepository extends JpaRepository<Node, Integer> {
    
    /**
     * 根据文本和类型查找节点
     */
    Optional<Node> findByTextAndType(String text, String type);
    
    /**
     * 查找所有指定类型的节点
     */
    List<Node> findByType(String type);
    
    /**
     * 根据文本查找Tag类型的节点
     */
    @Query("SELECT n FROM Node n WHERE n.text = :text AND n.type = 'Tag'")
    Optional<Node> findTagByText(@Param("text") String text);
    
    /**
     * 判断指定文本的Tag是否存在
     */
    boolean existsByTextAndType(String text, String type);
}
