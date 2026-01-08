package cn.edu.zjut.kbs.service;

import java.util.Map;

/**
 * 知识图谱服务接口
 */
public interface GraphService {
    
    /**
     * 获取思维导图数据
     */
    Map<String, Object> getMindmapData();
    
    /**
     * 更新知识的标签
     */
    void updateKnowledgeTag(Integer knowledgeId, String newTag);
    
    /**
     * 为知识添加标签（不删除原有标签）
     */
    void addKnowledgeTag(Integer knowledgeId, String tagName);
    
    /**
     * 从知识中移除标签
     */
    void removeKnowledgeTag(Integer knowledgeId, String tagName);
    
    /**
     * 创建新标签（顶级标签，挂载在根节点下）
     */
    void createTag(String tagName);
    
    /**
     * 创建子标签（嵌套标签，挂载在指定父标签下）
     */
    void createChildTag(String parentTagName, String childTagName);
    
    /**
     * 删除标签（同时从所有知识中移除该标签）
     */
    void deleteTag(String tagName);
}
