package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/knowledgeaudit")
public class KnowledgeAuditController {
    
    @Autowired
    private FileService fileService;
    
    @PostMapping("/audit/{id}")
    public Result<String> knowledgeAudit(@PathVariable Integer id, @RequestParam String status) {
        try {
            boolean success = fileService.knowledgeAudit(id, status);
            if (success) {
                String message = "approved".equals(status) ? "审核通过" : "审核拒绝";
                return Result.success(message);
            } else {
                return Result.error("审核操作失败");
            }
        } catch (Exception e) {
            return Result.error("审核操作失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/pending")
    public Result<List<String>> getPendingAuditFiles() {
        try {
            List<String> pendingFiles = fileService.getPendingAuditFiles();
            return Result.success(pendingFiles);
        } catch (Exception e) {
            return Result.error("获取待审核文件失败: " + e.getMessage());
        }
    }
}