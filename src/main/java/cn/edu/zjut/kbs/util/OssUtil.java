package cn.edu.zjut.kbs.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.PutObjectRequest;
import com.aliyun.oss.model.PutObjectResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

/**
 * 阿里云 OSS 工具类
 * 用于将文件上传到阿里云对象存储服务
 */
@Slf4j
@Component
public class OssUtil {
    
    @Value("${aliyun.oss.endpoint:}")
    private String endpoint;
    
    @Value("${aliyun.oss.accessKeyId:}")
    private String accessKeyId;
    
    @Value("${aliyun.oss.accessKeySecret:}")
    private String accessKeySecret;
    
    @Value("${aliyun.oss.bucketName:}")
    private String bucketName;
    
    @Value("${aliyun.oss.region:}")
    private String region;
    
    @Value("${aliyun.oss.urlPrefix:}")
    private String urlPrefix;
    
    /**
     * 上传文件到 OSS（MultipartFile）
     * 
     * @param file 要上传的文件
     * @param folder OSS 中的文件夹路径（如: "documents/"）
     * @return 文件的访问 URL
     * @throws IOException 上传失败时抛出异常
     */
    public String uploadFile(MultipartFile file, String folder) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".") 
            ? originalFilename.substring(originalFilename.lastIndexOf(".")) 
            : "";
        String fileName = UUID.randomUUID().toString() + extension;
        String objectName = folder + fileName;
        
        try (InputStream inputStream = file.getInputStream()) {
            return uploadToOss(inputStream, objectName);
        }
    }
    
    /**
     * 上传文件到 OSS（File）
     * 
     * @param file 要上传的文件
     * @param folder OSS 中的文件夹路径（如: "documents/"）
     * @return 文件的访问 URL
     * @throws IOException 上传失败时抛出异常
     */
    public String uploadFile(File file, String folder) throws IOException {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("文件不存在");
        }
        
        String fileName = file.getName();
        String objectName = folder + fileName;
        
        try (InputStream inputStream = new FileInputStream(file)) {
            return uploadToOss(inputStream, objectName);
        }
    }
    
    /**
     * 上传文件到 OSS（指定对象名）
     * 
     * @param file 要上传的文件
     * @param objectName OSS 对象名（完整路径，如: "documents/xxx.pdf"）
     * @return 文件的访问 URL
     * @throws IOException 上传失败时抛出异常
     */
    public String uploadFileWithName(MultipartFile file, String objectName) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        try (InputStream inputStream = file.getInputStream()) {
            return uploadToOss(inputStream, objectName);
        }
    }
    
    /**
     * 上传文件到 OSS（核心方法）
     * 
     * @param inputStream 文件输入流
     * @param objectName OSS 对象名
     * @return 文件的访问 URL
     * @throws IOException 上传失败时抛出异常
     */
    private String uploadToOss(InputStream inputStream, String objectName) throws IOException {
        // 检查配置
        if (endpoint == null || endpoint.isEmpty() || 
            accessKeyId == null || accessKeyId.isEmpty() || 
            accessKeySecret == null || accessKeySecret.isEmpty() || 
            bucketName == null || bucketName.isEmpty()) {
            throw new IllegalStateException("OSS 配置未完成，请检查 application.yml");
        }
        
        OSS ossClient = null;
        try {
            // 创建 OSS 客户端
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            
            // 创建 PutObjectRequest 对象
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, inputStream);
            
            // 上传文件
            PutObjectResult result = ossClient.putObject(putObjectRequest);
            
            // 生成文件访问 URL
            String fileUrl = urlPrefix != null && !urlPrefix.isEmpty() 
                ? urlPrefix + "/" + objectName 
                : "https://" + bucketName + "." + endpoint + "/" + objectName;
            
            log.info("文件上传成功: objectName={}, url={}", objectName, fileUrl);
            return fileUrl;
            
        } catch (Exception e) {
            log.error("文件上传到 OSS 失败: objectName={}, error={}", objectName, e.getMessage(), e);
            throw new IOException("文件上传失败: " + e.getMessage(), e);
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
    
    /**
     * 删除 OSS 中的文件
     * 
     * @param objectName OSS 对象名
     * @return 是否删除成功
     */
    public boolean deleteFile(String objectName) {
        if (objectName == null || objectName.isEmpty()) {
            return false;
        }
        
        OSS ossClient = null;
        try {
            ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret);
            ossClient.deleteObject(bucketName, objectName);
            log.info("文件删除成功: objectName={}", objectName);
            return true;
        } catch (Exception e) {
            log.error("文件删除失败: objectName={}, error={}", objectName, e.getMessage(), e);
            return false;
        } finally {
            if (ossClient != null) {
                ossClient.shutdown();
            }
        }
    }
    
    /**
     * 从完整 URL 中提取 objectName
     * 
     * @param fileUrl 文件的完整 URL
     * @return OSS 对象名
     */
    public String extractObjectName(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return null;
        }
        
        // 如果使用了自定义域名前缀
        if (urlPrefix != null && !urlPrefix.isEmpty() && fileUrl.startsWith(urlPrefix)) {
            return fileUrl.substring(urlPrefix.length() + 1);
        }
        
        // 标准 OSS URL 格式: https://bucket.endpoint/objectName
        String prefix = "https://" + bucketName + "." + endpoint + "/";
        if (fileUrl.startsWith(prefix)) {
            return fileUrl.substring(prefix.length());
        }
        
        return fileUrl;
    }
}
