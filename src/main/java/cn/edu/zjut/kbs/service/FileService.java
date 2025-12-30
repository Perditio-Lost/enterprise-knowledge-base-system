package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.Set;
import java.util.ArrayList;

@Slf4j
@Service
public class FileService {
    
    @Autowired
    private FileParsingService fileParsingService;
    
    @Autowired
    private RedisUtil redisUtil;
    
    private static final String REDIS_FILE_KEY_PREFIX = "file:doc:";
    
    public Integer fileUpload(MultipartFile file, String username, String title, String tags, String keywords) throws Exception {
        // 1. 解析文件内容
        String content = fileParsingService.parseFile(file);
        
        // 2. 生成文件ID（使用时间戳）
        Integer fileId = (int) System.currentTimeMillis();
        
        // 3. 存储到Redis
        String redisKey = REDIS_FILE_KEY_PREFIX + fileId;
        
        // 创建包含文件信息的JSON字符串，匹配数据库字段结构
        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("{");
        jsonBuilder.append("\"id\":").append(fileId).append(",");
        // num字段：使用fileId作为编号
        jsonBuilder.append("\"num\":\"KB").append(fileId).append("\",");
        jsonBuilder.append("\"title\":\"").append(escapeJson(title != null && !title.trim().isEmpty() ? title : file.getOriginalFilename())).append("\",");
        jsonBuilder.append("\"keywords\":\"").append(escapeJson(keywords != null ? keywords : "")).append("\",");
        jsonBuilder.append("\"uploader\":\"").append(escapeJson(username)).append("\",");
        jsonBuilder.append("\"uploaded_at\":\"").append(OffsetDateTime.now()).append("\",");
        jsonBuilder.append("\"updated_at\":\"").append(OffsetDateTime.now()).append("\",");
        jsonBuilder.append("\"views\":0,");
        jsonBuilder.append("\"favorites\":0,");
        // knowledge_content 表字段
        jsonBuilder.append("\"file_url\":\"\",");
        jsonBuilder.append("\"content\":\"").append(escapeJson(content)).append("\",");
        // 额外字段
        jsonBuilder.append("\"originalFilename\":\"").append(escapeJson(file.getOriginalFilename())).append("\",");
        jsonBuilder.append("\"tags\":\"").append(escapeJson(tags != null ? tags : "")).append("\"");
        jsonBuilder.append("}");
        
        String jsonContent = jsonBuilder.toString();
        
        // 记录 Redis 中存储的内容
        log.info("Redis存储: {}", jsonContent);
        
        redisUtil.set(redisKey, jsonContent, 30, java.util.concurrent.TimeUnit.DAYS); // 30天过期

        return fileId;
    }
    
    public boolean knowledgeAudit(Integer fileId, String status) {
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
                String extractedContent = extractContentFromJson(content);
                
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
    
    public java.util.List<String> getPendingAuditFiles() {
        // 获取所有在Redis中的文件键
        java.util.Set<String> keys = redisUtil.getKeys(REDIS_FILE_KEY_PREFIX + "*");
        java.util.List<String> pendingFiles = new java.util.ArrayList<>();
        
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
    
    private String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        return input.replace("\\", "\\\\")
                   .replace("\"", "\\\"")
                   .replace("\n", "\\n")
                   .replace("\r", "\\r")
                   .replace("\t", "\\t");
    }
    
    private String extractContentFromJson(String jsonContent) {
        // 简单地从JSON中提取content字段的值
        try {
            // 找到"content":"开始的位置
            int contentStart = jsonContent.indexOf("\"content\":\"");
            if (contentStart != -1) {
                contentStart += 11; // 跳过"content":"这11个字符
                
                // 找到content结束的位置（找到下一个未转义的双引号）
                int contentEnd = -1;
                boolean escaped = false;
                for (int i = contentStart; i < jsonContent.length(); i++) {
                    char c = jsonContent.charAt(i);
                    
                    if (!escaped && c == '"') {
                        contentEnd = i;
                        break;
                    }
                    
                    if (c == '\\') {
                        escaped = !escaped;
                    } else {
                        escaped = false;
                    }
                }
                
                if (contentEnd != -1) {
                    return jsonContent.substring(contentStart, contentEnd);
                }
            }
        } catch (Exception e) {
            log.error("解析JSON内容时出错: {}", e.getMessage(), e);
        }
        
        // 如果解析失败，返回原始内容
        return jsonContent;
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
    
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') <= 0) {
            return "unknown"; // 使用"unknown"作为默认文件类型，避免空值问题
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return fileName.substring(lastDotIndex + 1).toLowerCase(); // 转换为小写以保持一致性
    }
}