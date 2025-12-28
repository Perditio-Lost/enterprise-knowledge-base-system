package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.FileDocument;
import cn.edu.zjut.kbs.repository.FileDocumentRepository;
import cn.edu.zjut.kbs.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class FileDocumentService {
    
    @Autowired
    private FileDocumentRepository fileDocumentRepository;
    
    @Autowired
    private FileParsingService fileParsingService;
    
    @Autowired
    private RedisUtil redisUtil;
    
    private static final String REDIS_DOCUMENT_KEY_PREFIX = "file:doc:";
    
    public FileDocument uploadAndParse(MultipartFile file, String username) throws Exception {
        // 1. 解析文件内容
        String content = fileParsingService.parseFile(file);
        
        // 2. 创建文件文档实体
        FileDocument document = new FileDocument();
        document.setTitle(file.getOriginalFilename());
        document.setContent(content);
        document.setOriginalFilename(file.getOriginalFilename());
        document.setFileSize(file.getSize());
        document.setFileType(getFileExtension(file.getOriginalFilename()));
        document.setUploadedBy(username);
        document.setUploadTime(OffsetDateTime.now());
        
        // 3. 保存到数据库
        FileDocument savedDocument = fileDocumentRepository.save(document);
        
        // 4. 存储到Redis
        String redisKey = REDIS_DOCUMENT_KEY_PREFIX + savedDocument.getId();
        redisUtil.set(redisKey, content, 30, java.util.concurrent.TimeUnit.DAYS); // 30天过期
        
        return savedDocument;
    }
    
    public List<FileDocument> getDocumentsByUser(String username) {
        return fileDocumentRepository.findByUploadedBy(username);
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf('.') <= 0) {
            return "unknown"; // 使用"unknown"作为默认文件类型，避免空值问题
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return fileName.substring(lastDotIndex + 1).toLowerCase(); // 转换为小写以保持一致性
    }
}