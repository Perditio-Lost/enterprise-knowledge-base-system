package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.entity.FileDocument;
import cn.edu.zjut.kbs.service.FileDocumentService;
import cn.edu.zjut.kbs.util.RedisVerificationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Redis验证控制器
 * 用于验证文件文档是否成功存储到Redis中
 */
@RestController
@RequestMapping("/api/redis-verification")
public class RedisVerificationController {
    
    @Autowired
    private RedisVerificationUtil redisVerificationUtil;
    
    @Autowired
    private FileDocumentService fileDocumentService;
    
    @GetMapping("/status")
    public Result<Map<String, Object>> getRedisStatus() {
        Map<String, Object> status = new HashMap<>();
        java.util.Set<String> keys = redisVerificationUtil.getFileDocumentKeys();
        status.put("totalDocumentsInRedis", keys.size());
        status.put("keys", keys);
        redisVerificationUtil.printFileDocumentsInRedis();
        return Result.success(status);
    }
    
    @GetMapping("/document/{id}")
    public Result<Map<String, Object>> checkDocumentInRedis(@PathVariable Integer id) {
        Map<String, Object> result = new HashMap<>();
        boolean exists = redisVerificationUtil.isDocumentInRedis(id);
        result.put("documentId", id);
        result.put("existsInRedis", exists);
        if (exists) {
            String content = redisVerificationUtil.getDocumentContentFromRedis(id);
            result.put("contentLength", content != null ? content.length() : 0);
            result.put("contentPreview", content != null ? 
                content.length() > 100 ? content.substring(0, 100) + "..." : content : null);
        }
        return Result.success(result);
    }
    
    @GetMapping("/documents")
    public Result<List<FileDocument>> getAllDocuments(@RequestParam("username") String username) {
        try {
            List<FileDocument> documents = fileDocumentService.getDocumentsByUser(username);
            return Result.success(documents);
        } catch (Exception e) {
            return Result.error("获取文档列表失败: " + e.getMessage());
        }
    }
}