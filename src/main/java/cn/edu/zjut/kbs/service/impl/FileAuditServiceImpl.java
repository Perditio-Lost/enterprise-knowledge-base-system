package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.dto.file.PendingFileRequest;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import cn.edu.zjut.kbs.entity.KnowledgeContent;
import cn.edu.zjut.kbs.entity.KnowledgeFile;
import cn.edu.zjut.kbs.enums.RoleEnum;
import cn.edu.zjut.kbs.repository.KnowledgeBaseRepository;
import cn.edu.zjut.kbs.repository.KnowledgeContentRepository;
import cn.edu.zjut.kbs.repository.KnowledgeFileRepository;
import cn.edu.zjut.kbs.repository.VectorSectionRepository;
import cn.edu.zjut.kbs.service.FileAuditService;
import cn.edu.zjut.kbs.service.VectorStorageService;
import cn.edu.zjut.kbs.util.FileTmpUtil;
import cn.edu.zjut.kbs.util.JwtUtil;
import cn.edu.zjut.kbs.util.LuceneUtil;
import cn.edu.zjut.kbs.util.OssUtil;
import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

import java.io.File;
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
    private KnowledgeFileRepository knowledgeFileRepository;
    
    @Autowired
    private LuceneUtil luceneUtil;
    
    @Autowired
    private VectorStorageService vectorStorageService;
    
    @Autowired
    private VectorSectionRepository vectorSectionRepository;
    
    @Autowired
    private cn.edu.zjut.kbs.repository.AccountRepository accountRepository;
    
    @Autowired
    private OssUtil ossUtil;
    
    @Autowired
    private FileTmpUtil fileTmpUtil;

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
        
        // 提取 num 用于后续操作
        String num = unescapeJsonString(extractFieldFromJson(content, "num"));

        // 3. 非通过状态直接处理
        if ("rejected".equals(status)) {
            redisUtil.delete(redisKey);
            log.info("文件审核拒绝，已从Redis删除，文件ID: {}", fileId);
            
            // 删除临时文件目录
            if (num != null && !num.isEmpty()) {
                try {
                    boolean deleted = fileTmpUtil.deleteTmpDirectory(num);
                    if (deleted) {
                        log.info("临时文件目录已删除: {}", num);
                    } else {
                        log.warn("临时文件目录删除失败或不存在: {}", num);
                    }
                } catch (Exception e) {
                    log.error("删除临时文件目录失败: {}, 错误: {}", num, e.getMessage(), e);
                }
            }
            
            return true;
        }

        if (!"approved".equals(status)) {
            log.warn("无效的审核状态: {}", status);
            return false;
        }

        log.info("开始处理审核通过的文件，文件ID: {}", fileId);

        // 4. 解析并反转义 JSON 字段
        // num已经在前面提取过了
        String title = unescapeJsonString(extractFieldFromJson(content, "title"));
        String keywords = unescapeJsonString(extractFieldFromJson(content, "keywords"));
        String tagsStr = extractFieldFromJson(content, "tags"); // 提取 tags 字段
        String uploaderUsername = unescapeJsonString(extractFieldFromJson(content, "uploader"));
        String uploadedAtStr = unescapeJsonString(extractFieldFromJson(content, "uploaded_at"));
        String originalFilename = unescapeJsonString(extractFieldFromJson(content, "originalFilename"));

        // 根据 username 查找用户 ID
        cn.edu.zjut.kbs.entity.Account account = accountRepository.findByUsername(uploaderUsername)
                .orElseThrow(() -> new RuntimeException("未找到用户: " + uploaderUsername));
        Integer uploaderId = account.getId();
        log.info("查找到上传者: username={}, userId={}", uploaderUsername, uploaderId);

        String originalContent = unescapeJsonString(extractFieldFromJson(content, "content"));
        String correctedContent = unescapeJsonString(extractFieldFromJson(content, "content_corrected"));
        String pinyinContent = unescapeJsonString(extractFieldFromJson(content, "content_pinyin"));
        String pinyinShortContent = unescapeJsonString(extractFieldFromJson(content, "content_pinyin_short"));
        
        // 确保必需字段不为 null 或空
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
        
        // 5. 从临时目录获取原文件并上传到OSS
        String fileUrl = "";
        try {
            // 获取临时目录中的文件
            String[] tmpFiles = fileTmpUtil.listFiles(num);
            if (tmpFiles != null && tmpFiles.length > 0) {
                // 使用原始文件名
                File tmpFile = fileTmpUtil.getFile(num, originalFilename);
                if (tmpFile != null && tmpFile.exists()) {
                    // 构建OSS文件名: num-originalFilename
                    String ossFileName = num + "-" + originalFilename;
                    log.info("开始上传文件到OSS: {}", ossFileName);
                    
                    // 上传到OSS的/file目录
                    fileUrl = ossUtil.uploadFileWithName(
                        new org.springframework.mock.web.MockMultipartFile(
                            "file",
                            tmpFile.getName(),
                            null,
                            new java.io.FileInputStream(tmpFile)
                        ),
                        "file/" + ossFileName
                    );
                    log.info("文件上传到OSS成功: {}", fileUrl);
                } else {
                    log.warn("临时文件不存在: num={}, filename={}", num, originalFilename);
                }
            } else {
                log.warn("临时目录为空: num={}", num);
            }
        } catch (Exception e) {
            log.error("上传文件到OSS失败: num={}, error={}", num, e.getMessage(), e);
            // OSS上传失败不影响主流程，继续执行
        }

        // 6. 检查是否已存在相同num的KnowledgeBase，如果有则追加文件
        // 同一批上传的文件拥有相同的num（batchId），应该关联到同一个知识库
        KnowledgeBase knowledgeBase = knowledgeBaseRepository.findByNum(num).orElse(null);
        boolean isNewKnowledge = (knowledgeBase == null);
        
        log.info("审核文件: num={}, title={}, isNewKnowledge={}", num, title, isNewKnowledge);
        
        if (isNewKnowledge) {
            // 创建新的KnowledgeBase
            knowledgeBase = new KnowledgeBase();
            knowledgeBase.setNum(num);
            knowledgeBase.setTitle(title);
            knowledgeBase.setKeywords(keywords);
            knowledgeBase.setTags(tagsArray); // 设置 tags 数组
            knowledgeBase.setUploaderId(uploaderId);
            knowledgeBase.setUploadedAt(uploadedAt);
            knowledgeBase.setUpdatedAt(uploadedAt);
            log.info("创建新的知识库: title={}, num={}", title, num);
        } else {
            // 更新已存在的KnowledgeBase（同一批上传的后续文件）
            knowledgeBase.setUpdatedAt(uploadedAt);
            log.info("找到已存在的知识库（相同num）: id={}, num={}, title={}, 将追加文件", knowledgeBase.getId(), num, knowledgeBase.getTitle());
        }

        KnowledgeBase savedKnowledgeBase = knowledgeBaseRepository.save(knowledgeBase);

        // 7. 保存 KnowledgeContent（如果是新知识或需要追加内容）
        if (isNewKnowledge) {
            // 新知识：创建新的KnowledgeContent
            KnowledgeContent knowledgeContent = new KnowledgeContent();
            knowledgeContent.setKbId(savedKnowledgeBase.getId());
            knowledgeContent.setContent(originalContent);
            knowledgeContent.setContentCorrected(correctedContent);
            knowledgeContent.setContentPinyin(pinyinContent);
            knowledgeContent.setContentPinyinShort(pinyinShortContent);
            
            KnowledgeContent savedKnowledgeContent = knowledgeContentRepository.save(knowledgeContent);
            log.info(
                "KnowledgeContent保存成功 kbId={}, contentLen={}, correctedLen={}",
                savedKnowledgeContent.getKbId(),
                originalContent.length(),
                correctedContent.length()
            );
        } else {
            // 已存在的知识：追加内容到现有的KnowledgeContent
            KnowledgeContent existingContent = knowledgeContentRepository.findById(savedKnowledgeBase.getId()).orElse(null);
            if (existingContent != null) {
                log.info("开始追加内容: kbId={}, 原内容长度={}, 新内容长度={}", 
                    savedKnowledgeBase.getId(), 
                    existingContent.getContent().length(), 
                    originalContent.length());
                
                // 追加新内容（使用换行分隔）
                existingContent.setContent(existingContent.getContent() + "\n\n--- 新文件 ---\n\n" + originalContent);
                existingContent.setContentCorrected(existingContent.getContentCorrected() + "\n\n" + correctedContent);
                existingContent.setContentPinyin(existingContent.getContentPinyin() + "\n\n" + pinyinContent);
                existingContent.setContentPinyinShort(existingContent.getContentPinyinShort() + "\n\n" + pinyinShortContent);
                
                KnowledgeContent savedContent = knowledgeContentRepository.save(existingContent);
                log.info("已追加内容到现有KnowledgeContent, kbId={}, 追加后总长度={}", 
                    savedKnowledgeBase.getId(), 
                    savedContent.getContent().length());
            } else {
                // 如果不存在，则创建新的
                KnowledgeContent knowledgeContent = new KnowledgeContent();
                knowledgeContent.setKbId(savedKnowledgeBase.getId());
                knowledgeContent.setContent(originalContent);
                knowledgeContent.setContentCorrected(correctedContent);
                knowledgeContent.setContentPinyin(pinyinContent);
                knowledgeContent.setContentPinyinShort(pinyinShortContent);
                knowledgeContentRepository.save(knowledgeContent);
                log.info("为已存在的知识库创建 KnowledgeContent, kbId={}", savedKnowledgeBase.getId());
            }
        }
        
        // 8. 如果有文件URL，保存到 knowledge_file 表
        if (fileUrl != null && !fileUrl.isEmpty()) {
            KnowledgeFile knowledgeFile = new KnowledgeFile();
            knowledgeFile.setKbId(savedKnowledgeBase.getId());
            knowledgeFile.setFileUrl(fileUrl);
            knowledgeFileRepository.save(knowledgeFile);
            log.info("KnowledgeFile保存成功 kbId={}, fileUrl={}", savedKnowledgeBase.getId(), fileUrl);
        }

        // 9. 建立或更新 Lucene 索引
        try {
            if (isNewKnowledge) {
                // 新知识：添加新索引
                luceneUtil.addDocumentToIndex(
                        savedKnowledgeBase.getId(),
                        title,
                        originalContent,
                        correctedContent,
                        pinyinContent,
                        pinyinShortContent
                );
                log.info("Lucene索引已创建，知识库ID={}", savedKnowledgeBase.getId());
            } else {
                // 已存在的知识：由于是同一批上传的文件，需要更新索引为完整内容
                log.info("检测到同批次追加文件，更新Lucene索引...");
                
                // 先删除旧索引（忽略删除错误）
                try {
                    luceneUtil.deleteDocumentFromIndex(savedKnowledgeBase.getId());
                    log.info("已删除旧Lucene索引: kbId={}", savedKnowledgeBase.getId());
                } catch (Exception e) {
                    log.warn("删除旧Lucene索引时出错（可能不存在）: kbId={}", savedKnowledgeBase.getId());
                }
                
                // 获取完整的内容用于索引
                KnowledgeContent fullContent = knowledgeContentRepository.findById(savedKnowledgeBase.getId()).orElse(null);
                if (fullContent != null) {
                    luceneUtil.addDocumentToIndex(
                            savedKnowledgeBase.getId(),
                            title,
                            fullContent.getContent(),
                            fullContent.getContentCorrected(),
                            fullContent.getContentPinyin(),
                            fullContent.getContentPinyinShort()
                    );
                    log.info("Lucene索引已更新，知识库ID={}", savedKnowledgeBase.getId());
                }
            }
        } catch (Exception e) {
            log.error("Lucene索引操作失败，知识库ID={}", savedKnowledgeBase.getId(), e);
            // 索引失败不影响主流程，不抛出异常
        }

        // 10. 向量化存储到 vector_sections
        log.info("开始向量化处理，知识库ID={}", savedKnowledgeBase.getId());
        try {
            if (isNewKnowledge) {
                // 新知识：直接向量化当前内容
                vectorStorageService.handleFileUpload(savedKnowledgeBase.getId().longValue(), correctedContent);
                log.info("向量化存储完成（新知识），知识库ID={}", savedKnowledgeBase.getId());
            } else {
                // 已存在的知识：由于是同一批上传的文件，直接追加向量即可，不需要删除重建
                log.info("检测到同批次追加文件，直接追加向量...");
                
                // 直接追加新文件的向量，不删除旧的
                vectorStorageService.handleFileUpload(savedKnowledgeBase.getId().longValue(), correctedContent);
                log.info("向量化存储完成（追加内容），知识库ID={}", savedKnowledgeBase.getId());
            }
        } catch (Exception e) {
            // 向量化失败不影响主流程，只记录日志，不抛出异常
            log.error("向量化存储失败，知识库ID={}，错误: {}", savedKnowledgeBase.getId(), e.getMessage(), e);
        }

        // 11. 注册事务后置处理：只在事务成功提交后才删除 Redis 和临时文件
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                // 事务成功提交后才执行 Redis 删除
                redisUtil.delete(redisKey);
                log.info("Redis 缓存已清理，文件ID: {}", fileId);
                
                // 删除当前文件（不是整个目录）
                try {
                    File tmpFile = fileTmpUtil.getFile(num, originalFilename);
                    if (tmpFile != null && tmpFile.exists()) {
                        boolean deleted = tmpFile.delete();
                        if (deleted) {
                            log.info("临时文件已删除: {}/{}", num, originalFilename);
                        } else {
                            log.warn("临时文件删除失败: {}/{}", num, originalFilename);
                        }
                    }
                    
                    // 检查目录是否为空，如果为空则删除目录
                    String[] remainingFiles = fileTmpUtil.listFiles(num);
                    if (remainingFiles == null || remainingFiles.length == 0) {
                        boolean dirDeleted = fileTmpUtil.deleteTmpDirectory(num);
                        if (dirDeleted) {
                            log.info("临时目录已删除（目录为空）: {}", num);
                        }
                    } else {
                        log.info("临时目录仍有其他文件，保留目录: {}, 剩余文件数: {}", num, remainingFiles.length);
                    }
                } catch (Exception e) {
                    log.error("删除临时文件失败: {}/{}, 错误: {}", num, originalFilename, e.getMessage(), e);
                }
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
}