package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.entity.FileDocument;
import cn.edu.zjut.kbs.service.FileDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/files")
public class FileDocumentController {
    
    @Autowired
    private FileDocumentService fileDocumentService;
    
    @PostMapping("/upload")
    public Result<FileDocument> uploadFileDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("username") String username) {
        try {
            if (file.isEmpty()) {
                return Result.error("文件不能为空");
            }
            
            if (file.getOriginalFilename() == null || file.getOriginalFilename().trim().isEmpty()) {
                return Result.error("文件名不能为空");
            }
            
            FileDocument document = fileDocumentService.uploadAndParse(file, username);
            return Result.success(document);
        } catch (Exception e) {
            return Result.error("文件上传失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/list")
    public Result<List<FileDocument>> getFileDocuments(@RequestParam("username") String username) {
        try {
            List<FileDocument> documents = fileDocumentService.getDocumentsByUser(username);
            return Result.success(documents);
        } catch (Exception e) {
            return Result.error("获取文档列表失败: " + e.getMessage());
        }
    }
}