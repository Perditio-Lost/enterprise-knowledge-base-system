package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.util.JwtUtil;
import cn.edu.zjut.kbs.util.OssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;

/**
 * OSS文件上传控制器
 * 用于头像等文件的上传
 */
@Slf4j
@RestController
@RequestMapping("/api/oss")
public class OssController {
    
    @Autowired
    private OssUtil ossUtil;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    /**
     * 上传文件到OSS
     * @param file 文件
     * @param path 存储路径（如: avatar, documents等）
     * @param request HTTP请求
     * @return 文件URL
     */
    @PostMapping("/upload")
    public Result<String> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", defaultValue = "misc") String path,
            HttpServletRequest request) {
        
        try {
            // 验证用户登录状态
            Integer userId = getUserIdFromToken(request);
            if (userId == null) {
                return Result.error("未登录");
            }
            
            // 验证文件
            if (file == null || file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            // 验证文件大小（5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                return Result.error("文件大小不能超过5MB");
            }
            
            log.info("开始上传文件到OSS: userId={}, filename={}, path={}", 
                    userId, file.getOriginalFilename(), path);
            
            // 确保路径以/结尾
            String folder = path.endsWith("/") ? path : path + "/";
            
            // 上传文件到OSS
            String fileUrl = ossUtil.uploadFile(file, folder);
            
            log.info("文件上传成功: userId={}, fileUrl={}", userId, fileUrl);
            
            return Result.success(fileUrl, "上传成功");
            
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error("上传失败: " + e.getMessage());
        }
    }
    
    /**
     * 从Token中获取用户ID
     */
    private Integer getUserIdFromToken(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                return jwtUtil.getUserIdFromToken(token);
            }
            return null;
        } catch (Exception e) {
            log.warn("获取用户ID失败: {}", e.getMessage());
            return null;
        }
    }
}
