package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            if (file.getOriginalFilename() == null || file.getOriginalFilename().trim().isEmpty()) {
                return Result.error("文件名不能为空");
            }
            
            Integer fileId = fileService.fileUpload(file, username, title, tags, keywords);
            
            java.util.Map<String, Object> response = new java.util.HashMap<>();
            response.put("message", "File stored in Redis with ID: " + fileId);
            response.put("id", fileId);
            
            return Result.success(response);
        } catch (Exception e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    public Result<String> getFiles(@RequestParam("username") String username) {
        try {
            return Result.success("当前功能仅存储到Redis，不提供文件列表功能");
        } catch (Exception e) {
            return Result.error("获取文件列表失败: " + e.getMessage());
        }
    }
}