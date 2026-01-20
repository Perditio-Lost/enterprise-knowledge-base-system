package cn.edu.zjut.kbs.service.impl;

import cn.edu.zjut.kbs.service.FileUploadService;
import cn.edu.zjut.kbs.util.FileParsingUtil;
import cn.edu.zjut.kbs.util.FileTmpUtil;
import cn.edu.zjut.kbs.util.HanLPUtil;
import cn.edu.zjut.kbs.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
public class FileUploadServiceImpl implements FileUploadService {
    
    @Autowired
    private RedisUtil redisUtil;
    
    @Autowired
    private FileTmpUtil fileTmpUtil;
    
    private static final String REDIS_FILE_KEY_PREFIX = "file:doc:";
    
    @Override
    public java.util.Map<String, Object> fileUpload(MultipartFile file, String username, String title, String tags, String keywords, String batchId) throws Exception {
        String num = null;
        try {
            // 1. 生成唯一标识符
            // 如果提供了batchId，使用它作为num的基础，确保同一批文件使用相同的num
            if (batchId != null && !batchId.trim().isEmpty()) {
                num = batchId;
                log.info("使用现有batchId: {}", num);
            } else {
                // 生成新的批次ID（使用时间戳）
                String uniqueId = String.valueOf(System.currentTimeMillis() / 1000);
                num = "KB" + uniqueId;
                log.info("生成新的batchId: {}", num);
            }
            
            // 2. 先保存原文件到临时目录 /data/tmp/{num}/
            log.info("开始保存原文件到临时目录: {}, num: {}", file.getOriginalFilename(), num);
            String tmpFilePath = fileTmpUtil.saveToTmp(file, num);
            log.info("原文件已保存到临时目录: {}", tmpFilePath);
            
            // 3. 解析文件内容
            log.info("开始解析文件: {}", file.getOriginalFilename());
            String content = FileParsingUtil.parseFile(file);
            log.info("文件解析完成，内容长度: {}", content.length());
            
            // 4. 使用HanLP处理文本：标准化 -> 生成拼音
            log.info("开始使用HanLP处理文本");
            HanLPUtil.ProcessedText processedText = HanLPUtil.processText(content);
            log.info("HanLP文本处理完成");
            
            // 5. 存储到Redis
            // 为每个文件生成唯一的fileId（使用秒级时间戳，确保在Integer范围内）
            // 但它们共享相同的num（batchId）
            long currentTimeSeconds = System.currentTimeMillis() / 1000;
            int uniqueId = (int) currentTimeSeconds;
            
            // 如果同一秒内有多个文件，递增1来避免冲突
            String redisKey = REDIS_FILE_KEY_PREFIX + uniqueId;
            int counter = 0;
            while (redisUtil.hasKey(redisKey) && counter < 100) {
                uniqueId++;
                redisKey = REDIS_FILE_KEY_PREFIX + uniqueId;
                counter++;
            }
            
            // 创建包含文件信息的JSON字符串，匹配数据库字段结构
            StringBuilder jsonBuilder = new StringBuilder();
            jsonBuilder.append("{");
            // num字段：使用batchId作为编号，确保同一批文件的num相同
            jsonBuilder.append("\"num\":\"").append(num).append("\",");
            jsonBuilder.append("\"title\":\"").append(escapeJson(title != null && !title.trim().isEmpty() ? title : file.getOriginalFilename())).append("\",");
            jsonBuilder.append("\"keywords\":\"").append(escapeJson(keywords != null ? keywords : "")).append("\",");
            jsonBuilder.append("\"uploader\":\"").append(escapeJson(username)).append("\",");  // 仍然存储username以便在审核时查找用户ID
            String currentTime = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            jsonBuilder.append("\"uploaded_at\":\"").append(escapeJson(currentTime)).append("\",");
            jsonBuilder.append("\"updated_at\":\"").append(escapeJson(currentTime)).append("\",");
            // knowledge_content 表字段
            jsonBuilder.append("\"content\":\"").append(escapeJsonForNaturalLanguage(content)).append("\",");
            jsonBuilder.append("\"content_corrected\":\"").append(escapeJsonForNaturalLanguage(processedText.getCorrectedText())).append("\",");
            jsonBuilder.append("\"content_pinyin\":\"").append(escapeJsonForNaturalLanguage(processedText.getPinyin())).append("\",");
            jsonBuilder.append("\"content_pinyin_short\":\"").append(escapeJsonForNaturalLanguage(processedText.getPinyinFirstLetter())).append("\",");
            // 额外字段
            jsonBuilder.append("\"originalFilename\":\"").append(escapeJson(file.getOriginalFilename())).append("\",");
            jsonBuilder.append("\"tags\":\"").append(escapeJson(tags != null ? tags : "")).append("\"");
            jsonBuilder.append("}");
            
            String jsonContent = jsonBuilder.toString();
            
            // 记录 Redis 中存储的内容
            log.info("准备存储到Redis，键: {}", redisKey);
            log.info("文档元数据: num={}, title={}, uploader={}, originalFilename={}", 
                num, 
                title != null && !title.trim().isEmpty() ? title : file.getOriginalFilename(), 
                username, 
                file.getOriginalFilename());
            
            // 在存储到Redis之前，验证JSON是否格式正确
            try {
                // 验证JSON格式
                validateJson(jsonContent);
                
                redisUtil.set(redisKey, jsonContent, 30, java.util.concurrent.TimeUnit.DAYS); // 30天过期
                log.info("成功存储到Redis，键: {}", redisKey);
            } catch (Exception redisException) {
                log.error("存储到Redis失败，键: {}, 错误: {}", redisKey, redisException.getMessage(), redisException);
                throw new Exception("存储到Redis失败: " + redisException.getMessage());
            }

            // 返回fileId和batchId
            java.util.Map<String, Object> result = new java.util.HashMap<>();
            result.put("fileId", uniqueId);
            result.put("batchId", num);
            return result;
        } catch (Exception e) {
            log.error("文件上传过程中发生错误: {}", e.getMessage(), e);
            // 如果出错，清理临时文件
            if (num != null) {
                try {
                    fileTmpUtil.deleteTmpDirectory(num);
                    log.info("已清理临时文件目录: {}", num);
                } catch (Exception cleanupEx) {
                    log.warn("清理临时文件目录失败: {}, 错误: {}", num, cleanupEx.getMessage());
                }
            }
            // 重新抛出异常，让控制器处理
            throw e;
        }
    }
    
    private String escapeJson(String input) {
        if (input == null) {
            return "";
        }
        // 更全面的JSON转义，处理所有可能的特殊字符，包括Unicode字符
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\u2028': // 行分隔符
                    sb.append("\\u2028");
                    break;
                case '\u2029': // 段分隔符
                    sb.append("\\u2029");
                    break;
                default:
                    // 处理非ASCII字符，特别是中文字符
                    if (ch >= 0x0020 && ch <= 0x007e) {
                        sb.append(ch);
                    } else {
                        // 对Unicode字符使用\\u转义
                        String paddedHex = String.format("%04x", (int) ch);
                        sb.append('\\').append('u').append(paddedHex);
                    }
                    break;
            }
        }
        return sb.toString();
    }
    
    private String escapeJsonForNaturalLanguage(String input) {
        if (input == null) {
            return "";
        }
        // 更全面的JSON转义，处理所有可能的特殊字符，包括Unicode字符
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            char ch = input.charAt(i);
            switch (ch) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case '"':
                    sb.append("\\\"");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                case '\u2028': // 行分隔符
                    sb.append("\\u2028");
                    break;
                case '\u2029': // 段分隔符
                    sb.append("\\u2029");
                    break;
                default:
                    // 处理非ASCII字符，特别是中文字符
                    if (ch >= 0x0020 && ch <= 0x007e) {
                        sb.append(ch);
                    } else {
                        // 对Unicode字符使用\\u转义
                        String paddedHex = String.format("%04x", (int) ch);
                        sb.append('\\').append('u').append(paddedHex);
                    }
                    break;
            }
        }
        return sb.toString();
    }
    
    private void validateJson(String json) {
        // 简单验证JSON格式是否正确
        if (json == null || json.trim().isEmpty()) {
            throw new IllegalArgumentException("JSON字符串为空");
        }
        
        json = json.trim();
        if (!json.startsWith("{") || !json.endsWith("}")) {
            log.warn("JSON格式可能不正确: {}...{}", json.substring(0, Math.min(50, json.length())), 
                    json.substring(Math.max(0, json.length() - 20)));
        }
    }
}