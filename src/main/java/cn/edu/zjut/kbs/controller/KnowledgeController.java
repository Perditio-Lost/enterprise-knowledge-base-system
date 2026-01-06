package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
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
    public Result<KnowledgeBase> getById(@PathVariable Integer id) {
        try {
            log.info("收到获取知识库详情请求: id={}", id);
            KnowledgeBase kb = knowledgeBaseRepository.findById(id)
                    .orElseThrow(() -> new IllegalArgumentException("知识库不存在"));
            return Result.success(kb);
        } catch (Exception e) {
            log.error("获取知识库详情失败: {}", e.getMessage(), e);
            return Result.error(e.getMessage());
        }
    }
}
