package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.GraphService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 知识图谱控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/graph")
public class GraphController {

    @Autowired
    private GraphService graphService;

    /**
     * 获取思维导图数据
     */
    @GetMapping("/mindmap")
    public Result getMindmapData() {
        try {
            Map<String, Object> data = graphService.getMindmapData();
            return Result.success(data);
        } catch (Exception e) {
            log.error("获取思维导图数据失败", e);
            return Result.error("获取思维导图数据失败: " + e.getMessage());
        }
    }

    /**
     * 更新知识的标签（通过拖拽节点）
     * @param knowledgeId 知识ID
     * @param newTag 新标签
     */
    @PostMapping("/update-knowledge-tag")
    public Result updateKnowledgeTag(@RequestParam Integer knowledgeId, @RequestParam String newTag) {
        try {
            graphService.updateKnowledgeTag(knowledgeId, newTag);
            return Result.success("更新成功");
        } catch (Exception e) {
            log.error("更新知识标签失败", e);
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    /**
     * 为知识添加标签（不删除原有标签）
     * @param knowledgeId 知识ID
     * @param tagName 标签名称
     */
    @PostMapping("/add-knowledge-tag")
    public Result addKnowledgeTag(@RequestParam Integer knowledgeId, @RequestParam String tagName) {
        try {
            graphService.addKnowledgeTag(knowledgeId, tagName);
            return Result.success("添加标签成功");
        } catch (Exception e) {
            log.error("添加知识标签失败", e);
            return Result.error("添加失败: " + e.getMessage());
        }
    }

    /**
     * 从知识中移除标签
     * @param knowledgeId 知识ID
     * @param tagName 标签名称
     */
    @PostMapping("/remove-knowledge-tag")
    public Result removeKnowledgeTag(@RequestParam Integer knowledgeId, @RequestParam String tagName) {
        try {
            graphService.removeKnowledgeTag(knowledgeId, tagName);
            return Result.success("移除标签成功");
        } catch (Exception e) {
            log.error("移除知识标签失败", e);
            return Result.error("移除失败: " + e.getMessage());
        }
    }

    /**
     * 创建新的 Tag 节点（顶级标签）
     * @param tagName 标签名称
     */
    @PostMapping("/create-tag")
    public Result createTag(@RequestParam String tagName) {
        try {
            graphService.createTag(tagName);
            return Result.success("创建成功");
        } catch (Exception e) {
            log.error("创建标签失败", e);
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 创建子标签（嵌套标签）
     * @param parentTagName 父标签名称
     * @param childTagName 子标签名称
     */
    @PostMapping("/create-child-tag")
    public Result createChildTag(@RequestParam String parentTagName, @RequestParam String childTagName) {
        try {
            graphService.createChildTag(parentTagName, childTagName);
            return Result.success("创建子标签成功");
        } catch (Exception e) {
            log.error("创建子标签失败", e);
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    /**
     * 删除标签
     * @param tagName 标签名称
     */
    @PostMapping("/delete-tag")
    public Result deleteTag(@RequestParam String tagName) {
        try {
            graphService.deleteTag(tagName);
            return Result.success("删除成功");
        } catch (Exception e) {
            log.error("删除标签失败", e);
            return Result.error("删除失败: " + e.getMessage());
        }
    }
}
