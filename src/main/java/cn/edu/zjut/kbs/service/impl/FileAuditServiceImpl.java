package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.PendingFileDto;
import cn.edu.zjut.kbs.service.FileAuditService;
import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class FileAuditServiceImpl implements FileAuditService {
    
    @Autowired
    private RedisUtil redisUtil;
    
    private static final String REDIS_FILE_KEY_PREFIX = "file:doc:";
    
    @Override
    public boolean fileAudit(Integer fileId, String status) {
        // 检查当前用户是否有审核权限
        if (!hasAuditPermission()) {
            log.warn("用户没有审核权限，文件ID: {}", fileId);
            return false;
        }
        
        try {
            // 从Redis获取内容
            String redisKey = REDIS_FILE_KEY_PREFIX + fileId;
            String content = (String) redisUtil.get(redisKey);
            
            if (content == null) {
                log.warn("Redis中没有找到内容，文件ID: {}", fileId);
                return false; // Redis中没有找到内容
            }
            
            if ("approved".equals(status)) {
                // 审核通过，从JSON中提取内容
                
                // 从Redis中删除已审核的内容
                redisUtil.delete(redisKey);
                
                log.info("文件审核通过，已从Redis删除，文件ID: {}", fileId);
                return true;
            } else if ("rejected".equals(status)) {
                // 审核拒绝，从Redis中删除内容
                redisUtil.delete(redisKey);
                
                log.info("文件审核拒绝，已从Redis删除，文件ID: {}", fileId);
                return true;
            }
            
            log.warn("无效的审核状态: {}", status);
            return false;
        } catch (Exception e) {
            log.error("审核操作失败，文件ID: {}, 错误: {}", fileId, e.getMessage(), e);
            return false;
        }
    }
    
    @Override
    public List<String> getPendingAuditFiles() {
        // 检查当前用户是否有审核权限
        if (!hasAuditPermission()) {
            log.warn("用户没有查看待审核文件列表的权限");
            return new ArrayList<>(); // 返回空列表
        }
        
        // 获取所有在Redis中的文件键
        Set<String> keys = redisUtil.getKeys(REDIS_FILE_KEY_PREFIX + "*");
        List<String> pendingFiles = new ArrayList<>();
        
        for (String key : keys) {
            // 提取文件ID
            String idStr = key.replace(REDIS_FILE_KEY_PREFIX, "");
            try {
                Integer fileId = Integer.parseInt(idStr);
                // 从Redis获取文件信息
                String content = (String) redisUtil.get(key);
                if (content != null) {
                    String title = extractTitleFromJson(content);
                    pendingFiles.add("文件ID: " + fileId + ", 标题: " + title);
                }
            } catch (NumberFormatException e) {
                // 如果ID格式不正确，跳过
                log.warn("无效的文件ID格式: {}", idStr);
                continue;
            }
        }
        
        log.info("获取待审核文件数量: {}", pendingFiles.size());
        return pendingFiles;
    }
    
    @Override
    public List<PendingFileDto> getPendingAuditFilesDetailed() {
        // 检查当前用户是否有审核权限
        if (!hasAuditPermission()) {
            log.warn("用户没有查看待审核文件详细列表的权限");
            return new ArrayList<>(); // 返回空列表
        }
        
        // 获取所有在Redis中的文件键
        Set<String> keys = redisUtil.getKeys(REDIS_FILE_KEY_PREFIX + "*");
        List<PendingFileDto> pendingFiles = new ArrayList<>();
        
        for (String key : keys) {
            // 提取文件ID
            String idStr = key.replace(REDIS_FILE_KEY_PREFIX, "");
            try {
                Integer fileId = Integer.parseInt(idStr);
                // 从Redis获取文件信息
                String content = (String) redisUtil.get(key);
                if (content != null) {
                    PendingFileDto fileDto = parseJsonToDto(content, String.valueOf(fileId));
                    pendingFiles.add(fileDto);
                }
            } catch (NumberFormatException e) {
                // 如果ID格式不正确，跳过
                log.warn("无效的文件ID格式: {}", idStr);
                continue;
            }
        }
        
        log.info("获取待审核文件数量: {}", pendingFiles.size());
        return pendingFiles;
    }
    
    private PendingFileDto parseJsonToDto(String jsonContent, String fileId) {
        // 从JSON中提取所有字段
        String num = extractFieldFromJson(jsonContent, "num");
        String title = extractFieldFromJson(jsonContent, "title");
        String keywords = extractFieldFromJson(jsonContent, "keywords");
        String uploader = extractFieldFromJson(jsonContent, "uploader");
        String uploadedAt = extractFieldFromJson(jsonContent, "uploaded_at");
        String originalFilename = extractFieldFromJson(jsonContent, "originalFilename");
        String tags = extractFieldFromJson(jsonContent, "tags");
        String content = extractFieldFromJson(jsonContent, "content");
        
        return new PendingFileDto(fileId, num, title, keywords, uploader, uploadedAt, 
                                 originalFilename, tags, content);
    }
    
    private String extractFieldFromJson(String jsonContent, String fieldName) {
        try {
            String fieldPattern = "\"" + fieldName + "\":\"";
            int fieldStart = jsonContent.indexOf(fieldPattern);
            if (fieldStart != -1) {
                fieldStart += fieldPattern.length();
                
                int fieldEnd = -1;
                boolean escaped = false;
                for (int i = fieldStart; i < jsonContent.length(); i++) {
                    char c = jsonContent.charAt(i);
                    
                    if (!escaped && c == '"') {
                        fieldEnd = i;
                        break;
                    }
                    
                    if (c == '\\') {
                        escaped = !escaped;
                    } else {
                        escaped = false;
                    }
                }
                
                if (fieldEnd != -1) {
                    return jsonContent.substring(fieldStart, fieldEnd);
                }
            }
        } catch (Exception e) {
            log.error("解析JSON字段 {} 时出错: {}", fieldName, e.getMessage(), e);
        }
        
        return "";
    }
    
    private String extractTitleFromJson(String jsonContent) {
        // 从JSON中提取title字段的值
        try {
            int titleStart = jsonContent.indexOf("\"title\":\"");
            if (titleStart != -1) {
                titleStart += 9; // 跳过"title":"这9个字符
                
                int titleEnd = -1;
                boolean escaped = false;
                for (int i = titleStart; i < jsonContent.length(); i++) {
                    char c = jsonContent.charAt(i);
                    
                    if (!escaped && c == '"') {
                        titleEnd = i;
                        break;
                    }
                    
                    if (c == '\\') {
                        escaped = !escaped;
                    } else {
                        escaped = false;
                    }
                }
                
                if (titleEnd != -1) {
                    return jsonContent.substring(titleStart, titleEnd);
                }
            }
        } catch (Exception e) {
            log.error("解析JSON标题时出错: {}", e.getMessage(), e);
        }
        
        // 如果解析失败，返回未知文件
        return "未知文件";
    }
    
    private boolean hasAuditPermission() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        // 检查用户是否具有管理员或root角色
        return authentication.getAuthorities().stream()
                .anyMatch(grantedAuthority -> 
                    "ROLE_manager".equals(grantedAuthority.getAuthority()) || 
                    "ROLE_root".equals(grantedAuthority.getAuthority())
                );
    }
}