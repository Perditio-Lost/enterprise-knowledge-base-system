package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.FileUploadService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/file")
public class FileUploadController {
    
    @Autowired
    private FileUploadService fileUploadService;
    
    @PostMapping("/upload")
    public Result<java.util.Map<String, Object>> fileUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "keywords", required = false) String keywords) {
        
        // 从安全上下文获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = null;
        
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getPrincipal())) {
            username = authentication.getName();
        } else {
            log.error("用户未认证，无法上传文件");
            return Result.error("用户未认证");
        }
        
        try {
            log.info("收到文件上传请求，用户名: {}, 文件名: {}, 标题: {}", username, file.getOriginalFilename(), title);
            
            if (file.isEmpty()) {
                log.warn("上传的文件为空");
                return Result.error("文件不能为空");
            }
            
            if (file.getOriginalFilename() == null || file.getOriginalFilename().trim().isEmpty()) {
                log.warn("文件名为空");
                return Result.error("文件名不能为空");
            }
            
            Integer fileId = fileUploadService.fileUpload(file, username, title, tags, keywords);
            log.info("文件上传成功，Redis键: {}", fileId);
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "File stored in Redis");
            // 不再返回键信息，因为前端不需要知道具体的Redis键
            
            return Result.success(response);
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    public Result<String> getFiles() {
        // 从安全上下文获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = null;
        
        if (authentication != null && authentication.isAuthenticated() && 
            !"anonymousUser".equals(authentication.getPrincipal())) {
            username = authentication.getName();
        } else {
            log.error("用户未认证，无法获取文件列表");
            return Result.error("用户未认证");
        }
        
        try {
            log.info("获取文件列表，用户名: {}", username);
            return Result.success("当前功能仅存储到Redis，不提供文件列表功能");
        } catch (Exception e) {
            log.error("获取文件列表失败: {}", e.getMessage(), e);
            return Result.error("获取文件列表失败: " + e.getMessage());
        }
    }
}