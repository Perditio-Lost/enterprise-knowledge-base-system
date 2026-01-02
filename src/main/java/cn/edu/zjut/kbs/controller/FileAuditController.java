package cn.edu.zjut.kbs.controller;

import cn.edu.zjut.kbs.common.Result;
import cn.edu.zjut.kbs.dto.PendingFileDto;
import cn.edu.zjut.kbs.service.FileAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/file")
public class FileAuditController {
    
    @Autowired
    private FileAuditService fileAuditService;
    
    @PostMapping("/audit/{id}")
    public Result<String> fileAudit(@PathVariable Integer id, @RequestParam String status) {
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 检查权限
        boolean hasPermission = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> 
                    "ROLE_manager".equals(grantedAuthority.getAuthority()) || 
                    "ROLE_root".equals(grantedAuthority.getAuthority())
                );
        
        if (!hasPermission) {
            log.warn("用户 {} 尝试进行审核操作，但没有权限", username);
            return Result.error("没有审核权限");
        }
        
        try {
            log.info("开始审核文件，ID: {}, 状态: {}, 操作用户: {}", id, status, username);
            boolean success = fileAuditService.fileAudit(id, status);
            if (success) {
                String message = "approved".equals(status) ? "审核通过" : "审核拒绝";
                log.info("文件审核完成，ID: {}, 结果: {}", id, message);
                return Result.success(message);
            } else {
                log.warn("文件审核操作失败，ID: {}", id);
                return Result.error("审核操作失败");
            }
        } catch (Exception e) {
            log.error("文件审核操作失败，ID: {}, 错误: {}", id, e.getMessage(), e);
            return Result.error("审核操作失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/pending")
    public Result<List<String>> getPendingAuditFiles() {
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 检查权限
        boolean hasPermission = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> 
                    "ROLE_manager".equals(grantedAuthority.getAuthority()) || 
                    "ROLE_root".equals(grantedAuthority.getAuthority())
                );
        
        if (!hasPermission) {
            log.warn("用户 {} 尝试获取待审核文件列表，但没有权限", username);
            return Result.error("没有查看待审核文件的权限");
        }
        
        try {
            log.info("获取待审核文件列表，请求用户: {}", username);
            List<String> pendingFiles = fileAuditService.getPendingAuditFiles();
            log.info("获取到待审核文件数量: {}", pendingFiles.size());
            return Result.success(pendingFiles);
        } catch (Exception e) {
            log.error("获取待审核文件失败: {}", e.getMessage(), e);
            return Result.error("获取待审核文件失败: " + e.getMessage());
        }
    }
    
    @GetMapping("/pending/detailed")
    public Result<List<PendingFileDto>> getPendingAuditFilesDetailed() {
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        // 检查权限
        boolean hasPermission = authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> 
                    "ROLE_manager".equals(grantedAuthority.getAuthority()) || 
                    "ROLE_root".equals(grantedAuthority.getAuthority())
                );
        
        if (!hasPermission) {
            log.warn("用户 {} 尝试获取待审核文件详细列表，但没有权限", username);
            return Result.error("没有查看待审核文件的权限");
        }
        
        try {
            log.info("获取待审核文件详细列表，请求用户: {}", username);
            List<PendingFileDto> pendingFiles = fileAuditService.getPendingAuditFilesDetailed();
            log.info("获取到待审核文件数量: {}", pendingFiles.size());
            return Result.success(pendingFiles);
        } catch (Exception e) {
            log.error("获取待审核文件失败: {}", e.getMessage(), e);
            return Result.error("获取待审核文件失败: " + e.getMessage());
        }
    }
}