package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.FileUploadService;
import cn.edu.zjut.kbs.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/api/file")
public class FileUploadController {
    
    @Autowired
    private FileUploadService fileUploadService;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @PostMapping("/upload")
    public Result<java.util.Map<String, Object>> fileUpload(
            HttpServletRequest request,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "keywords", required = false) String keywords,
            @RequestParam(value = "batchId", required = false) String batchId) {
        
        // 从请求头获取 JWT 令牌并解析用户信息
        String token = request.getHeader("Authorization");
        String username = null;
        String role = null;
        
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                username = jwtUtil.getUsernameFromToken(token);
                role = jwtUtil.getRoleFromToken(token);
            }
        }
        
        // 检查用户角色权限
        if ((!"user".equals(role) && !"manager".equals(role) && !"root".equals(role))) {
            log.error("用户角色无效，无法上传文件: {}", role);
            return Result.error("用户角色无效");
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
            
            // 检查文件大小（50MB = 52428800 bytes）
            if (file.getSize() > 52428800) {
                log.warn("文件大小超过限制: {} bytes", file.getSize());
                return Result.error("文件大小不能超过50MB");
            }
            
            java.util.Map<String, Object> uploadResult = fileUploadService.fileUpload(file, username, title, tags, keywords, batchId);
            Integer fileId = (Integer) uploadResult.get("fileId");
            String returnedBatchId = (String) uploadResult.get("batchId");
            log.info("文件上传成功，Redis键: {}, batchId: {}", fileId, returnedBatchId);
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "File stored in Redis");
            response.put("id", fileId);
            // 返回batchId，供后续文件上传使用（如果是第一个文件，返回生成的batchId）
            response.put("batchId", returnedBatchId);
            
            return Result.success(response);
        } catch (IllegalArgumentException e) {
            log.error("参数错误: {}", e.getMessage(), e);
            return Result.error("参数错误: " + e.getMessage());
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    public Result<String> getFiles(HttpServletRequest request) {
        // 从请求头获取 JWT 令牌并解析用户信息
        String token = request.getHeader("Authorization");
        String username = null;
        String role = null;
        
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtil.validateToken(token)) {
                username = jwtUtil.getUsernameFromToken(token);
                role = jwtUtil.getRoleFromToken(token);
            }
        }
        
        // 检查用户角色权限
        if ((!"user".equals(role) && !"manager".equals(role) && !"root".equals(role))) {
            log.error("用户角色无效，无法获取文件列表: {}", role);
            return Result.error("用户角色无效");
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