package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.PendingFileRequest;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.service.FileAuditService;
import cn.edu.zjut.kbs.util.JwtUtil;
import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Slf4j
@Service
public class FileAuditServiceImpl implements FileAuditService {
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Autowired
    private JwtUtil jwtUtil;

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
    public List<PendingFileRequest> getPendingAuditFilesDetailed() {
        // 检查当前用户是否有审核权限
        if (!hasAuditPermission()) {
            log.warn("用户没有查看待审核文件详细列表的权限");
            return new ArrayList<>(); // 返回空列表
        }
        
        // 获取所有在Redis中的文件键
        Set<String> keys = redisUtil.getKeys(REDIS_FILE_KEY_PREFIX + "*");
        List<PendingFileRequest> pendingFiles = new ArrayList<>();
        
        for (String key : keys) {
            // 提取文件ID
            String idStr = key.replace(REDIS_FILE_KEY_PREFIX, "");
            try {
                Integer fileId = Integer.parseInt(idStr);
                // 从Redis获取文件信息
                String content = (String) redisUtil.get(key);
                if (content != null) {
                    PendingFileRequest fileDto = parseJsonToDto(content, String.valueOf(fileId));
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
    
    private PendingFileRequest parseJsonToDto(String jsonContent, String fileId) {
        // 从JSON中提取所有字段
        String num = extractFieldFromJson(jsonContent, "num");
        String title = extractFieldFromJson(jsonContent, "title");
        String keywords = extractFieldFromJson(jsonContent, "keywords");
        String uploader = extractFieldFromJson(jsonContent, "uploader");
        String uploadedAt = extractFieldFromJson(jsonContent, "uploaded_at");
        String originalFilename = extractFieldFromJson(jsonContent, "originalFilename");
        String tags = extractFieldFromJson(jsonContent, "tags");
        String content = extractFieldFromJson(jsonContent, "content");
        
        // 对内容进行转义字符处理，使预览时显示实际字符
        content = unescapeJsonString(content);
        title = unescapeJsonString(title);
        keywords = unescapeJsonString(keywords);
        uploader = unescapeJsonString(uploader);
        uploadedAt = unescapeJsonString(uploadedAt);
        originalFilename = unescapeJsonString(originalFilename);
        tags = unescapeJsonString(tags);
        
        return new PendingFileRequest(fileId, num, title, keywords, uploader, uploadedAt,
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
                    
                    if (c == '\\' && !escaped) {
                        escaped = true;
                        continue;
                    }
                    
                    if (!escaped && c == '"') {
                        fieldEnd = i;
                        break;
                    }
                    
                    escaped = false;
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
            String fieldPattern = "\"title\":\"";
            int fieldStart = jsonContent.indexOf(fieldPattern);
            if (fieldStart != -1) {
                fieldStart += fieldPattern.length();
                
                int fieldEnd = -1;
                boolean escaped = false;
                for (int i = fieldStart; i < jsonContent.length(); i++) {
                    char c = jsonContent.charAt(i);
                    
                    if (c == '\\' && !escaped) {
                        escaped = true;
                        continue;
                    }
                    
                    if (!escaped && c == '"') {
                        fieldEnd = i;
                        break;
                    }
                    
                    escaped = false;
                }
                
                if (fieldEnd != -1) {
                    return jsonContent.substring(fieldStart, fieldEnd);
                }
            }
        } catch (Exception e) {
            log.error("解析JSON标题时出错: {}", e.getMessage(), e);
        }
        
        // 如果解析失败，返回未知文件
        return "未知文件";
    }
    
    private boolean hasAuditPermission() {
        // 从请求头获取JWT令牌
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            log.warn("没有找到JWT令牌");
            return false;
        }
        
        String token = bearerToken.substring(7);
        
        // 验证令牌是否有效
        if (!jwtUtil.validateToken(token)) {
            log.warn("JWT令牌无效或已过期");
            return false;
        }
        
        try {
            String roleStr = jwtUtil.getRoleFromToken(token);
            if (roleStr == null) {
                log.warn("无法从JWT令牌中获取角色信息");
                return false;
            }
            
            // 检查角色是否为管理员或root
            RoleEnum role = RoleEnum.valueOf(roleStr.toLowerCase());
            boolean hasPermission = role == RoleEnum.manager || role == RoleEnum.root;
            
            if (!hasPermission) {
                log.warn("用户角色 {} 没有审核权限", roleStr);
            }
            
            return hasPermission;
        } catch (Exception e) {
            log.error("检查审核权限时出错: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * 将JSON字符串中的转义字符转换为实际字符
     * @param jsonString 包含转义字符的JSON字符串
     * @return 转换后的字符串，其中\n \t等转义字符被替换为实际字符
     */
    private String unescapeJsonString(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return jsonString;
        }
        
        return jsonString
            .replace("\\n", "\n")      // 换行符
            .replace("\\t", "\t")      // 制表符
            .replace("\\r", "\r")      // 回车符
            .replace("\\\"", "\"")     // 双引号
            .replace("\\'", "'")       // 单引号
            .replace("\\\\", "\\");    // 反斜杠
    }
}