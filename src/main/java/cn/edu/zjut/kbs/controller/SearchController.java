package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.dto.SearchResult;
import cn.edu.zjut.kbs.service.SearchService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 搜索控制器
 */
@RestController
@RequestMapping("/api/search")
@Slf4j
public class SearchController {
    
    @Autowired
    private SearchService searchService;
    
    /**
     * 基础搜索
     */
    @GetMapping
    public ResponseEntity<List<SearchResult>> search(@RequestParam String q) {
        log.info("接收到搜索请求，查询: {}", q);
        List<SearchResult> results = searchService.search(q);
        log.info("搜索完成，返回 {} 个结果", results.size());
        return ResponseEntity.ok(results);
    }
    
    /**
     * 高级搜索
     */
    @PostMapping("/advanced")
    public ResponseEntity<List<SearchResult>> advancedSearch(
            @RequestParam(required = false, defaultValue = "") String q,
            @RequestParam(required = false, defaultValue = "") String tags,
            @RequestParam(required = false, defaultValue = "") String dateRange) {
        log.info("接收到高级搜索请求，查询: '{}', 标签: '{}', 日期范围: '{}'", q, tags, dateRange);
        
        // 如果q参数是undefined（字符串），转换为空字符串
        String query = (q != null && !q.equals("undefined")) ? q : "";
        String tagFilters = (tags != null && !tags.equals("undefined")) ? tags : "";
        String dateRangeParam = (dateRange != null && !dateRange.equals("undefined")) ? dateRange : "";
        
        List<SearchResult> results = searchService.advancedSearch(query, tagFilters, dateRangeParam);
        log.info("高级搜索完成，返回 {} 个结果", results.size());
        return ResponseEntity.ok(results);
    }
    
    /**
     * 重建搜索索引
     */
    @PostMapping("/rebuild-index")
    public ResponseEntity<String> rebuildIndex() {
        log.info("接收到重建索引请求");
        try {
            searchService.rebuildIndex();
            log.info("重建索引请求已处理");
            return ResponseEntity.ok("索引重建成功");
        } catch (Exception e) {
            log.error("重建索引失败: {}", e.getMessage(), e);
            return ResponseEntity.status(500).body("索引重建失败: " + e.getMessage());
        }
    }
}