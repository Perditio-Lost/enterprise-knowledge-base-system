package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.service.FileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/knowledgeaudit")
public class KnowledgeAuditController {
    
    @Autowired
    private FileService fileService;
    
    @PostMapping("/audit/{id}")
    public Result<String> knowledgeAudit(@PathVariable Integer id, @RequestParam String status) {
        try {
            log.info("开始审核文件，ID: {}, 状态: {}", id, status);
            boolean success = fileService.knowledgeAudit(id, status);
            if (success) {
                String message = "approved".equals(status) ? "审核通过" : "审核拒绝";
                log.info("文件审核完成，ID: {}, 结果: {}", id, message);
                return Result.success(message);
            } else {
                log.warn("文件审核操作失败，ID: {}", id);
                return Result.error("审核操作失败");
            }
        } catch (Exception e) {
            log.error("审核操作失败，ID: {}, 错误: {}", id, e.getMessage(), e);
            return Result.error("审核操作失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/pending")
    public Result<List<String>> getPendingAuditFiles() {
        try {
            log.info("获取待审核文件列表");
            List<String> pendingFiles = fileService.getPendingAuditFiles();
            log.info("获取到待审核文件数量: {}", pendingFiles.size());
            return Result.success(pendingFiles);
        } catch (Exception e) {
            log.error("获取待审核文件失败: {}", e.getMessage(), e);
            return Result.error("获取待审核文件失败: " + e.getMessage());
        }
    }
}