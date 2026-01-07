package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeDetailDTO;
import cn.edu.zjut.kbs.entity.Account;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.repository.AccountRepository;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @GetMapping("/list")
    public Result<List<KnowledgeBase>> listAll() {
        try {
            log.info("收到查询所有知识库请求");
            List<KnowledgeBase> list = knowledgeBaseRepository.findAll();
            return Result.success(list);
        } catch (Exception e) {
            log.error("查询知识库失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/search")
    public Result<List<KnowledgeBase>> search(@RequestParam String keyword) {
        try {
            log.info("收到搜索知识库请求: keyword={}", keyword);
            List<KnowledgeBase> list = knowledgeBaseRepository.searchByKeyword(keyword);
            return Result.success(list);
        } catch (Exception e) {
            log.error("搜索知识库失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
    
    @GetMapping("/{id}")
    public Result<KnowledgeDetailDTO> getById(@PathVariable Integer id) {
        try {
            log.info("收到获取知识库详情请求: id={}", id);
            KnowledgeBase kb = knowledgeBaseRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("知识库不存在"));
            
            // 创建DTO并填充数据
            KnowledgeDetailDTO dto = new KnowledgeDetailDTO();
            dto.setId(kb.getId());
            dto.setNum(kb.getNum());
            dto.setTitle(kb.getTitle());
            dto.setTags(kb.getTags());
            dto.setKeywords(kb.getKeywords());
            dto.setUploaderId(kb.getUploaderId());
            dto.setUploadedAt(kb.getUploadedAt());
            dto.setUpdatedAt(kb.getUpdatedAt());
            dto.setViews(kb.getViews());
            dto.setFavorites(kb.getFavorites());
            
            // 获取上传者用户名
            if (kb.getUploaderId() != null) {
                Account uploader = accountRepository.findById(kb.getUploaderId()).orElse(null);
                if (uploader != null) {
                    dto.setUploader(uploader.getUsername());
                }
            }
            
            return Result.success(dto);
        } catch (Exception e) {
            log.error("获取知识库详情失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据单个标签查询知识库（包含该标签的所有知识库）
     */
    @GetMapping("/tag/{tag}")
    public Result<List<KnowledgeBase>> findByTag(@PathVariable String tag) {
        try {
            log.info("收到按标签查询请求: tag={}", tag);
            List<KnowledgeBase> list = knowledgeBaseRepository.findByTagsContaining(tag);
            return Result.success(list);
        } catch (Exception e) {
            log.error("按标签查询失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据多个标签查询知识库（包含任意一个标签的知识库）
     * @param tags 多个标签，用逗号分隔，例如: "Java,Spring,数据库"
     */
    @GetMapping("/tags")
    public Result<List<KnowledgeBase>> findByTags(@RequestParam String tags) {
        try {
            log.info("收到按多标签查询请求: tags={}", tags);
            String[] tagArray = tags.split(",");
            // 去除空格
            for (int i = 0; i < tagArray.length; i++) {
                tagArray[i] = tagArray[i].trim();
            }
            List<KnowledgeBase> list = knowledgeBaseRepository.findByTagsOverlap(tagArray);
            return Result.success(list);
        } catch (Exception e) {
            log.error("按多标签查询失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有使用中的标签列表（去重）
     */
    @GetMapping("/tags/all")
    public Result<List<String>> getAllTags() {
        try {
            log.info("收到获取所有标签请求");
            List<KnowledgeBase> allKbs = knowledgeBaseRepository.findAll();
            // 收集所有标签并去重
            java.util.Set<String> tagSet = new java.util.HashSet<>();
            for (KnowledgeBase kb : allKbs) {
                if (kb.getTags() != null) {
                    for (String tag : kb.getTags()) {
                        if (tag != null && !tag.trim().isEmpty()) {
                            tagSet.add(tag.trim());
                        }
                    }
                }
            }
            List<String> tagList = new java.util.ArrayList<>(tagSet);
            java.util.Collections.sort(tagList); // 排序
            return Result.success(tagList);
        } catch (Exception e) {
            log.error("获取所有标签失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
