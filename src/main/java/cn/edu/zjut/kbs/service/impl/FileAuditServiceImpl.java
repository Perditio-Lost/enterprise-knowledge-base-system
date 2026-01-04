package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.PendingFileRequest;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.service.FileAuditService;
import cn.edu.zjut.kbs.util.HanLPUtil;
import cn.edu.zjut.kbs.util.JwtUtil;
import cn.edu.zjut.kbs.util.LuceneUtil;
import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import java.time.OffsetDateTime;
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
    
    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;
    
    @Autowired
    private KnowledgeContentRepository knowledgeContentRepository;
    
    @Autowired
    private LuceneUtil luceneUtil;
    
    @Autowired
    private cn.edu.zjut.kbs.repository.AccountRepository accountRepository;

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
                // 审核通过，将内容存入数据库并建立Lucene索引
                log.info("开始处理审核通过的文件，文件ID: {}", fileId);
                
                // 从Redis中解析JSON内容
                String num = extractFieldFromJson(content, "num");
                String title = extractFieldFromJson(content, "title");
                String keywords = extractFieldFromJson(content, "keywords");
                String uploader = extractFieldFromJson(content, "uploader");
                String uploadedAtStr = extractFieldFromJson(content, "uploaded_at");
                String originalContent = extractFieldFromJson(content, "content");
                String correctedContent = extractFieldFromJson(content, "content_corrected");
                String pinyinContent = extractFieldFromJson(content, "content_pinyin");
                String pinyinShortContent = extractFieldFromJson(content, "content_pinyin_short");
                
                // 对内容进行转义字符处理
                title = unescapeJsonString(title);
                keywords = unescapeJsonString(keywords);
                uploader = unescapeJsonString(uploader);
                uploadedAtStr = unescapeJsonString(uploadedAtStr);
                originalContent = unescapeJsonString(originalContent);
                correctedContent = unescapeJsonString(correctedContent);
                pinyinContent = unescapeJsonString(pinyinContent);
                pinyinShortContent = unescapeJsonString(pinyinShortContent);
                
                // 将上传时间字符串转换为OffsetDateTime
                OffsetDateTime uploadedAt = OffsetDateTime.parse(uploadedAtStr);
                
                // 创建KnowledgeBase实体并保存到数据库
                KnowledgeBase knowledgeBase = new KnowledgeBase();
                knowledgeBase.setNum(num);
                knowledgeBase.setTitle(title);
                knowledgeBase.setKeywords(keywords);
                knowledgeBase.setUploader(uploader);
                knowledgeBase.setUploadedAt(uploadedAt);
                knowledgeBase.setUpdatedAt(uploadedAt);
                
                KnowledgeBase savedKnowledgeBase = knowledgeBaseRepository.save(knowledgeBase);
                
                // 创建KnowledgeContent实体并保存到数据库
                KnowledgeContent knowledgeContent = new KnowledgeContent();
                knowledgeContent.setKbId(savedKnowledgeBase.getId());
                knowledgeContent.setContent(originalContent);
                knowledgeContent.setContentCorrected(correctedContent);
                knowledgeContent.setContentPinyin(pinyinContent);
                knowledgeContent.setContentPinyinShort(pinyinShortContent);

                KnowledgeContent savedKnowledgeContent;
                try {
                    savedKnowledgeContent = knowledgeContentRepository.save(knowledgeContent);
                    
                    log.info("保存后的KnowledgeContent实体:");
                    log.info("  kbId: {}", savedKnowledgeContent.getKbId());
                    log.info("  content长度: {}", savedKnowledgeContent.getContent() != null ? savedKnowledgeContent.getContent().length() : 0);
                    log.info("  contentCorrected长度: {}", savedKnowledgeContent.getContentCorrected() != null ? savedKnowledgeContent.getContentCorrected().length() : 0);
                    log.info("  contentPinyin长度: {}", savedKnowledgeContent.getContentPinyin() != null ? savedKnowledgeContent.getContentPinyin().length() : 0);
                    log.info("  contentPinyinShort长度: {}", savedKnowledgeContent.getContentPinyinShort() != null ? savedKnowledgeContent.getContentPinyinShort().length() : 0);
                    log.info("保存知识内容实体: {}", savedKnowledgeContent);
                } catch (Exception e) {
                    log.error("保存KnowledgeContent实体时发生异常: {}", e.getMessage(), e);
                    log.error("原始content长度: {}", knowledgeContent.getContent() != null ? knowledgeContent.getContent().length() : 0);
                    log.error("原始contentCorrected长度: {}", knowledgeContent.getContentCorrected() != null ? knowledgeContent.getContentCorrected().length() : 0);
                    throw e; // 重新抛出异常
                }

                // 建立Lucene索引
                try {
                    luceneUtil.addDocumentToIndex(
                        savedKnowledgeBase.getId(),
                        title,
                        originalContent,
                        correctedContent,
                        pinyinContent,
                        pinyinShortContent
                    );
                    log.info("Lucene索引已为知识库ID {} 创建", savedKnowledgeBase.getId());
                } catch (Exception e) {
                    log.error("创建Lucene索引失败，知识库ID: {}, 错误: {}", savedKnowledgeBase.getId(), e.getMessage(), e);
                    e.printStackTrace(); // 添加更详细的错误信息
                    // 即使索引创建失败，也要继续完成其他操作
                }

                // 从Redis中删除已审核的内容
                redisUtil.delete(redisKey);

                log.info("文件审核通过，已保存到数据库和Lucene索引，文件ID: {}", fileId);
                log.info("KnowledgeBase ID: {}, KnowledgeContent ID: {} 都已处理完成", savedKnowledgeBase.getId(), savedKnowledgeContent.getKbId());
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
        String contentCorrected = extractFieldFromJson(jsonContent, "content_corrected");
        String contentPinyin = extractFieldFromJson(jsonContent, "content_pinyin");
        String contentPinyinShort = extractFieldFromJson(jsonContent, "content_pinyin_short");
        
        // 对内容进行转义字符处理，使预览时显示实际字符
        content = unescapeJsonString(content);
        title = unescapeJsonString(title);
        keywords = unescapeJsonString(keywords);
        uploader = unescapeJsonString(uploader);
        uploadedAt = unescapeJsonString(uploadedAt);
        originalFilename = unescapeJsonString(originalFilename);
        tags = unescapeJsonString(tags);
        contentCorrected = unescapeJsonString(contentCorrected);
        contentPinyin = unescapeJsonString(contentPinyin);
        contentPinyinShort = unescapeJsonString(contentPinyinShort);
        
        return new PendingFileRequest(fileId, num, title, keywords, uploader, uploadedAt,
                                 originalFilename, tags, content, contentCorrected,
                                 contentPinyin, contentPinyinShort);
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
            boolean hasPermission = (role == RoleEnum.manager || role == RoleEnum.root);
            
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
     * @return 转换后的字符串，其中\\n \\t等转义字符被替换为实际字符
     */
    private String unescapeJsonString(String jsonString) {
        if (jsonString == null || jsonString.isEmpty()) {
            return jsonString;
        }
        
        String result = jsonString
            .replace("\\n", "\n")      // 换行符
            .replace("\\t", "\t")      // 制表符
            .replace("\\r", "\r")      // 回车符
            .replace("\\\"", "\"")     // 双引号
            .replace("\\'", "'")       // 单引号
            .replace("\\\\", "\\");    // 反斜杠
        
        // 处理Unicode转义序列 (\\uXXXX)
        result = unescapeUnicode(result);
        
        return result;
    }
    
    /**
     * 处理Unicode转义序列
     * @param input 包含Unicode转义序列的字符串
     * @return 转换后的字符串
     */
    private String unescapeUnicode(String input) {
        if (input == null) {
            return input;
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (ch == '\\' && i + 5 < input.length() && input.charAt(i + 1) == 'u') {
                // 提取Unicode转义序列
                String hexCode = input.substring(i + 2, i + 6);
                try {
                    int codePoint = Integer.parseInt(hexCode, 16);
                    sb.append((char) codePoint);
                    i += 5; // 跳过 \\uXXXX
                } catch (NumberFormatException e) {
                    // 如果不是有效的Unicode转义序列，则保留原字符
                    sb.append(ch);
                }
            } else {
                sb.append(ch);
            }
        }
        
        return sb.toString();
    }
}