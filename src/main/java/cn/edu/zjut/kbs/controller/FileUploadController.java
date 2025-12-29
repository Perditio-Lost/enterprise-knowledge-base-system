package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/fileupload")
public class FileUploadController {
    
    @Autowired
    private FileService fileService;
    
    @PostMapping("/upload")
    public Result<java.util.Map<String, Object>> fileUpload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("username") String username,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "keywords", required = false) String keywords) {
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
            
            Integer fileId = fileService.fileUpload(file, username, title, tags, keywords);
            log.info("文件上传成功，ID: {}", fileId);
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "File stored in Redis with ID: " + fileId);
            response.put("id", fileId);
            
            return Result.success(response);
        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    public Result<String> getFiles(@RequestParam("username") String username) {
        try {
            log.info("获取文件列表，用户名: {}", username);
            return Result.success("当前功能仅存储到Redis，不提供文件列表功能");
        } catch (Exception e) {
            log.error("获取文件列表失败: {}", e.getMessage(), e);
            return Result.error("获取文件列表失败: " + e.getMessage());
        }
    }
}