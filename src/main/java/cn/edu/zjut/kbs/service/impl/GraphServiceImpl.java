package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.Node;
import cn.edu.zjut.kbs.entity.Line;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.NodeRepository;
import cn.edu.zjut.kbs.repository.LineRepository;
import cn.edu.zjut.kbs.service.GraphService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 知识图谱服务实现
 */
@Slf4j
@Service
public class GraphServiceImpl implements GraphService {

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private NodeRepository nodeRepository;
    
    @Autowired
    private LineRepository lineRepository;

    @Override
    public Map<String, Object> getMindmapData() {
        List<KnowledgeBase> allKnowledge = knowledgeBaseRepository.findAll();
        
        // 收集所有标签（包括 nodes 表中的 Tag 和知识库中使用的标签）
        Set<String> allTagsSet = new HashSet<>();
        Map<Integer, Node> tagNodeMap = new HashMap<>(); // nodeId -> Node
        
        // 1. 从 nodes 表中收集所有 Tag 类型的节点
        List<Node> tagNodes = nodeRepository.findByType("Tag");
        for (Node node : tagNodes) {
            if (node.getText() != null && !node.getText().isEmpty()) {
                allTagsSet.add(node.getText());
                tagNodeMap.put(node.getId(), node);
            }
        }
        
        // 2. 从知识库中收集标签
        for (KnowledgeBase kb : allKnowledge) {
            if (kb.getTags() != null && kb.getTags().length > 0) {
                allTagsSet.addAll(Arrays.asList(kb.getTags()));
            }
        }
        
        // 3. 获取所有 lines 表中的 Tag 层级关系
        List<Line> allLines = lineRepository.findAll();
        Map<String, String> tagParentMap = new HashMap<>(); // 子Tag -> 父Tag
        Set<String> tagsWithParent = new HashSet<>(); // 有父节点的 Tag 集合
        
        for (Line line : allLines) {
            Node parentNode = tagNodeMap.get(line.getNodeup());
            Node childNode = tagNodeMap.get(line.getNodedown());
            
            if (parentNode != null && childNode != null && 
                "Tag".equals(childNode.getType())) {
                // 记录 Tag 之间的父子关系
                tagParentMap.put(childNode.getText(), parentNode.getText());
                tagsWithParent.add(childNode.getText());
            }
        }
        
        List<Map<String, Object>> nodes = new ArrayList<>();
        List<Map<String, Object>> edges = new ArrayList<>();
        
        // 4. 添加根节点 KBS
        nodes.add(createNode("root", "KBS", "root"));
        
        // 5. 添加所有 Tag 节点
        for (String tag : allTagsSet) {
            nodes.add(createNode("tag-" + tag, tag, "tag"));
        }
        
        // 6. 添加 Tag 之间的层级关系边
        for (Map.Entry<String, String> entry : tagParentMap.entrySet()) {
            String childTag = entry.getKey();
            String parentTag = entry.getValue();
            edges.add(createEdge("tag-" + parentTag, "tag-" + childTag));
        }
        
        // 7. 将没有父节点的顶级 Tag 连接到根节点
        for (String tag : allTagsSet) {
            if (!tagsWithParent.contains(tag)) {
                edges.add(createEdge("root", "tag-" + tag));
            }
        }
        
        // 8. 添加所有知识节点（每个标签下的知识都是独立节点）
        int nodeIndex = 0;
        for (KnowledgeBase kb : allKnowledge) {
            // 知识节点连接到其所有标签
            if (kb.getTags() != null && kb.getTags().length > 0) {
                for (String tag : kb.getTags()) {
                    // 为每个标签下的知识创建唯一ID
                    String nodeId = "knowledge-" + kb.getId() + "-" + (nodeIndex++);
                    nodes.add(createNode(nodeId, kb.getTitle(), "knowledge", kb.getId()));
                    edges.add(createEdge("tag-" + tag, nodeId));
                }
            } else {
                // 没有标签的知识（如果存在）
                String nodeId = "knowledge-" + kb.getId() + "-" + (nodeIndex++);
                nodes.add(createNode(nodeId, kb.getTitle(), "knowledge", kb.getId()));
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("nodes", nodes);
        result.put("edges", edges);
        return result;
    }

    @Override
    @Transactional
    public void updateKnowledgeTag(Integer knowledgeId, String newTag) {
        KnowledgeBase kb = knowledgeBaseRepository.findById(knowledgeId)
                .orElseThrow(() -> new IllegalArgumentException("知识不存在"));
        
        // 将标签设置为只包含新标签
        kb.setTags(new String[]{newTag});
        knowledgeBaseRepository.save(kb);
        
        log.info("已更新知识 {} 的标签为: {}", knowledgeId, newTag);
    }

    @Override
    @Transactional
    public void addKnowledgeTag(Integer knowledgeId, String tagName) {
        KnowledgeBase kb = knowledgeBaseRepository.findById(knowledgeId)
                .orElseThrow(() -> new IllegalArgumentException("知识不存在"));
        
        // 获取当前标签列表
        List<String> tagsList = new ArrayList<>();
        if (kb.getTags() != null && kb.getTags().length > 0) {
            tagsList.addAll(Arrays.asList(kb.getTags()));
        }
        
        // 检查标签是否已存在
        if (tagsList.contains(tagName)) {
            throw new IllegalArgumentException("该知识已包含此标签");
        }
        
        // 添加新标签
        tagsList.add(tagName);
        kb.setTags(tagsList.toArray(new String[0]));
        knowledgeBaseRepository.save(kb);
        
        log.info("已为知识 {} 添加标签: {}", knowledgeId, tagName);
    }

    @Override
    @Transactional
    public void removeKnowledgeTag(Integer knowledgeId, String tagName) {
        KnowledgeBase kb = knowledgeBaseRepository.findById(knowledgeId)
                .orElseThrow(() -> new IllegalArgumentException("知识不存在"));
        
        // 获取当前标签列表
        if (kb.getTags() == null || kb.getTags().length == 0) {
            throw new IllegalArgumentException("该知识没有任何标签");
        }
        
        List<String> tagsList = new ArrayList<>(Arrays.asList(kb.getTags()));
        
        // 移除指定标签
        if (!tagsList.remove(tagName)) {
            throw new IllegalArgumentException("该知识不包含此标签");
        }
        
        kb.setTags(tagsList.toArray(new String[0]));
        knowledgeBaseRepository.save(kb);
        
        log.info("已从知识 {} 移除标签: {}", knowledgeId, tagName);
    }

    @Override
    @Transactional
    public void createTag(String tagName) {
        // 检查标签是否已存在（在 nodes 表或知识库中）
        boolean existsInNodes = nodeRepository.existsByTextAndType(tagName, "Tag");
        if (existsInNodes) {
            throw new IllegalArgumentException("标签已存在");
        }
        
        // 检查知识库中是否已使用该标签
        List<KnowledgeBase> allKnowledge = knowledgeBaseRepository.findAll();
        for (KnowledgeBase kb : allKnowledge) {
            if (kb.getTags() != null && Arrays.asList(kb.getTags()).contains(tagName)) {
                throw new IllegalArgumentException("标签已存在");
            }
        }
        
        // 在 nodes 表中创建新的 Tag 节点
        Node newTag = new Node();
        newTag.setText(tagName);
        newTag.setType("Tag");
        nodeRepository.save(newTag);
        
        log.info("创建顶级标签成功: {}, ID: {}", tagName, newTag.getId());
    }

    @Override
    @Transactional
    public void createChildTag(String parentTagName, String childTagName) {
        // 1. 检查子标签是否已存在
        boolean existsInNodes = nodeRepository.existsByTextAndType(childTagName, "Tag");
        if (existsInNodes) {
            throw new IllegalArgumentException("子标签已存在");
        }
        
        List<KnowledgeBase> allKnowledge = knowledgeBaseRepository.findAll();
        for (KnowledgeBase kb : allKnowledge) {
            if (kb.getTags() != null && Arrays.asList(kb.getTags()).contains(childTagName)) {
                throw new IllegalArgumentException("子标签已存在");
            }
        }
        
        // 2. 查找或创建父标签节点
        Optional<Node> parentTagOpt = nodeRepository.findTagByText(parentTagName);
        Node parentTag;
        
        if (!parentTagOpt.isPresent()) {
            // 父标签在 nodes 表中不存在，自动创建
            log.info("父标签 {} 不存在于 nodes 表，自动创建", parentTagName);
            parentTag = new Node();
            parentTag.setText(parentTagName);
            parentTag.setType("Tag");
            nodeRepository.save(parentTag);
        } else {
            parentTag = parentTagOpt.get();
        }
        
        // 3. 创建子标签节点
        Node childTag = new Node();
        childTag.setText(childTagName);
        childTag.setType("Tag");
        nodeRepository.save(childTag);
        
        // 4. 在 lines 表中创建父子关系
        Line line = new Line();
        line.setNodeup(parentTag.getId()); // 父节点（必须是 Tag）
        line.setNodedown(childTag.getId()); // 子节点
        lineRepository.save(line);
        
        log.info("创建嵌套标签成功: {} -> {}, 父ID: {}, 子ID: {}", 
                 parentTagName, childTagName, parentTag.getId(), childTag.getId());
    }

    @Override
    @Transactional
    public void deleteTag(String tagName) {
        log.info("开始删除标签: {}", tagName);
        
        // 1. 从所有知识的 tags 字段中移除该标签
        List<KnowledgeBase> allKnowledge = knowledgeBaseRepository.findAll();
        int updatedCount = 0;
        
        for (KnowledgeBase kb : allKnowledge) {
            if (kb.getTags() != null && kb.getTags().length > 0) {
                List<String> tagsList = new ArrayList<>(Arrays.asList(kb.getTags()));
                if (tagsList.remove(tagName)) {
                    // 更新标签数组
                    kb.setTags(tagsList.toArray(new String[0]));
                    knowledgeBaseRepository.save(kb);
                    updatedCount++;
                }
            }
        }
        
        log.info("已从 {} 个知识中移除标签: {}", updatedCount, tagName);
        
        // 2. 从 nodes 表中删除该标签节点
        Optional<Node> tagNode = nodeRepository.findTagByText(tagName);
        if (tagNode.isPresent()) {
            Node node = tagNode.get();
            
            // 删除与该节点相关的所有连线
            lineRepository.deleteByNodeup(node.getId());
            lineRepository.deleteByNodedown(node.getId());
            
            // 删除节点本身
            nodeRepository.delete(node);
            log.info("已从 nodes 表中删除标签: {}, ID: {}", tagName, node.getId());
        }
    }

    private Map<String, Object> createNode(String id, String label, String type) {
        return createNode(id, label, type, null);
    }

    private Map<String, Object> createNode(String id, String label, String type, Integer knowledgeId) {
        Map<String, Object> node = new HashMap<>();
        node.put("id", id);
        node.put("label", label);
        node.put("type", type);
        if (knowledgeId != null) {
            node.put("knowledgeId", knowledgeId);
        }
        return node;
    }

    private Map<String, Object> createEdge(String source, String target) {
        Map<String, Object> edge = new HashMap<>();
        edge.put("source", source);
        edge.put("target", target);
        return edge;
    }
}
