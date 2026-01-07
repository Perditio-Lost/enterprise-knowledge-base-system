package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.file.PendingFileRequest;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.service.FileAuditService;
//import cn.edu.zjut.kbs.service.VectorStorageService;
import cn.edu.zjut.kbs.util.JwtUtil;
import cn.edu.zjut.kbs.util.LuceneUtil;
import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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
    
//    @Autowired
//    private VectorStorageService vectorStorageService;
    
    @Autowired
    private cn.edu.zjut.kbs.repository.AccountRepository accountRepository;

    private static final String REDIS_FILE_KEY_PREFIX = "file:doc:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean fileAudit(Integer fileId, String status) throws IOException {
        // 1. 权限校验（不进事务核心逻辑）
        if (!hasAuditPermission()) {
            log.warn("用户没有审核权限，文件ID: {}", fileId);
            return false;
        }

        // 2. 从 Redis 获取内容
        String redisKey = REDIS_FILE_KEY_PREFIX + fileId;
        String content = (String) redisUtil.get(redisKey);
        if (content == null) {
            log.warn("Redis中没有找到内容，文件ID: {}", fileId);
            return false;
        }

        // 3. 非通过状态直接处理
        if ("rejected".equals(status)) {
            redisUtil.delete(redisKey);
            log.info("文件审核拒绝，已从Redis删除，文件ID: {}", fileId);
            return true;
        }

        if (!"approved".equals(status)) {
            log.warn("无效的审核状态: {}", status);
            return false;
        }

        log.info("开始处理审核通过的文件，文件ID: {}", fileId);

        // 4. 解析并反转义 JSON 字段
        String num = unescapeJsonString(extractFieldFromJson(content, "num"));
        String title = unescapeJsonString(extractFieldFromJson(content, "title"));
        String keywords = unescapeJsonString(extractFieldFromJson(content, "keywords"));
        String tagsStr = extractFieldFromJson(content, "tags"); // 提取 tags 字段
        String uploaderUsername = unescapeJsonString(extractFieldFromJson(content, "uploader"));
        String uploadedAtStr = unescapeJsonString(extractFieldFromJson(content, "uploaded_at"));

        // 根据 username 查找用户 ID
        cn.edu.zjut.kbs.entity.Account account = accountRepository.findByUsername(uploaderUsername)
                .orElseThrow(() -> new RuntimeException("未找到用户: " + uploaderUsername));
        Integer uploaderId = account.getId();
        log.info("查找到上传者: username={}, userId={}", uploaderUsername, uploaderId);

        String originalContent = unescapeJsonString(extractFieldFromJson(content, "content"));
        String correctedContent = unescapeJsonString(extractFieldFromJson(content, "content_corrected"));
        String pinyinContent = unescapeJsonString(extractFieldFromJson(content, "content_pinyin"));
        String pinyinShortContent = unescapeJsonString(extractFieldFromJson(content, "content_pinyin_short"));
        
        // 确保必需字段不为null或空
        if (originalContent == null) originalContent = "";
        if (correctedContent == null) correctedContent = originalContent; // 如果纠错内容为空，使用原始内容
        if (pinyinContent == null) pinyinContent = "";
        if (pinyinShortContent == null) pinyinShortContent = "";

        OffsetDateTime uploadedAt = OffsetDateTime.parse(uploadedAtStr);

        // 解析 tags 字符串为数组（去除转义符并按逗号分割）
        String[] tagsArray = null;
        if (tagsStr != null && !tagsStr.isEmpty()) {
            // 去除 JSON 转义符
            String unescapedTags = unescapeJsonString(tagsStr);
            // 按逗号分割并去除空白
            tagsArray = java.util.Arrays.stream(unescapedTags.split(","))
                    .map(String::trim)
                    .filter(tag -> !tag.isEmpty())
                    .toArray(String[]::new);
            log.info("解析 tags 数组: {}", java.util.Arrays.toString(tagsArray));
        }

        // 5. 保存 KnowledgeBase
        KnowledgeBase knowledgeBase = new KnowledgeBase();
        knowledgeBase.setNum(num);
        knowledgeBase.setTitle(title);
        knowledgeBase.setKeywords(keywords);
        knowledgeBase.setTags(tagsArray); // 设置 tags 数组
        knowledgeBase.setUploaderId(uploaderId);
        knowledgeBase.setUploadedAt(uploadedAt);
        knowledgeBase.setUpdatedAt(uploadedAt);

        KnowledgeBase savedKnowledgeBase = knowledgeBaseRepository.save(knowledgeBase);

        // 6. 保存 KnowledgeContent
        KnowledgeContent knowledgeContent = new KnowledgeContent();
        knowledgeContent.setKbId(savedKnowledgeBase.getId());
        knowledgeContent.setContent(originalContent);
        knowledgeContent.setContentCorrected(correctedContent);
        knowledgeContent.setContentPinyin(pinyinContent);
        knowledgeContent.setContentPinyinShort(pinyinShortContent);

        KnowledgeContent savedKnowledgeContent =
                knowledgeContentRepository.save(knowledgeContent);

        log.info(
                "KnowledgeContent保存成功 kbId={}, contentLen={}, correctedLen={}",
                savedKnowledgeContent.getKbId(),
                originalContent != null ? originalContent.length() : 0,
                correctedContent != null ? correctedContent.length() : 0
        );

        // 7. 建立 Lucene 索引（失败即回滚事务）
        luceneUtil.addDocumentToIndex(
                savedKnowledgeBase.getId(),
                title,
                originalContent,
                correctedContent,
                pinyinContent,
                pinyinShortContent
        );

        log.info("Lucene索引已创建，知识库ID={}", savedKnowledgeBase.getId());

        // 8. 异步向量化存储到 vector_sections（不阻塞审核流程）
        log.info("开始异步向量化处理，知识库ID={}", savedKnowledgeBase.getId());
        asyncVectorizeDocument(savedKnowledgeBase.getId().longValue(), correctedContent);
        log.info("向量化任务已提交，将在后台处理，知识库ID={}", savedKnowledgeBase.getId());

        // 9. 注册事务后置处理：只在事务成功提交后才删除 Redis
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // 事务成功提交后才执行 Redis 删除
                redisUtil.delete(redisKey);
                log.info("Redis 缓存已清理，文件ID: {}", fileId);
            }
        });

        log.info(
                "文件审核通过完成，fileId={}, kbId={}",
                fileId,
                savedKnowledgeBase.getId()
        );

        return true;
    }

    
    @Override
    public List<String> getPendingAuditFiles() {
        // 检查当前用户是否有审核权限
        if (!hasAuditPermission()) {
            log.warn("用户没有查看待审核文件列表的权限");
            return new ArrayList<>(); // 返回空列表
        }
        
        // 获取所有在 Redis 中的文件键
        Set<String> keys = redisUtil.getKeys(REDIS_FILE_KEY_PREFIX + "*");
        List<String> pendingFiles = new ArrayList<>();
        
        for (String key : keys) {
            // 提取文件 ID
            String idStr = key.replace(REDIS_FILE_KEY_PREFIX, "");
            try {
                int fileId = Integer.parseInt(idStr);
                // 从 Redis 获取文件信息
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
        
        // 获取所有在 Redis 中的文件键
        Set<String> keys = redisUtil.getKeys(REDIS_FILE_KEY_PREFIX + "*");
        List<PendingFileRequest> pendingFiles = new ArrayList<>();
        
        for (String key : keys) {
            // 提取文件 ID
            String idStr = key.replace(REDIS_FILE_KEY_PREFIX, "");
            try {
                Integer fileId = Integer.parseInt(idStr);
                // 从 Redis 获取文件信息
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
        // 从 JSON 中提取所有字段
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
        // 从 JSON 中提取 title 字段的值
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
        // 从请求头获取 JWT 令牌
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken == null || !bearerToken.startsWith("Bearer ")) {
            log.warn("没有找到 JWT 令牌");
            return false;
        }

        String token = bearerToken.substring(7);

        // 验证令牌是否有效
        if (!jwtUtil.validateToken(token)) {
            log.warn("JWT 令牌无效或已过期");
            return false;
        }

        try {
            String roleStr = jwtUtil.getRoleFromToken(token);
            if (roleStr == null) {
                log.warn("无法从 JWT 令牌中获取角色信息");
                return false;
            }

            // 检查角色是否为 manager 或 root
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
     * 将 JSON 字符串中的转义字符转换为实际字符
     * @param jsonString 包含转义字符的 JSON 字符串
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
     * 处理 Unicode 转义序列
     * @param input 包含 Unicode 转义序列的字符串
     * @return 转换后的字符串
     */
    private String unescapeUnicode(String input) {
        if (input == null) {
            return null;
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            if (ch == '\\' && i + 5 < input.length() && input.charAt(i + 1) == 'u') {
                // 提取 Unicode 转义序列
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
    
    /**
     * 异步向量化处理
     * 使用 @Async 注解在后台线程池中执行，不阻塞审核响应
     */
    @Async("asyncExecutor")
    public void asyncVectorizeDocument(Long kbId, String content) {
        try {
            log.info("[异步向量化] 开始处理，知识库ID={}, 线程: {}", kbId, Thread.currentThread().getName());
//            vectorStorageService.handleFileUpload(kbId, content);
            log.info("[异步向量化] 处理完成，知识库ID={}", kbId);


        } catch (Exception e) {
            log.error("[异步向量化] 处理失败，知识库ID={}，错误: {}", kbId, e.getMessage(), e);
            // 向量化失败不影响主流程，只记录日志
            // 后续可以通过定时任务或手动重试机制重新处理
        }
    }
}