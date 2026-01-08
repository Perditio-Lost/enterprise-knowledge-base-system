package cn.edu.zjut.kbs.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    
    java.util.Map<String, Object> fileUpload(MultipartFile file, String username, String title, String tags, String keywords, String batchId) throws Exception;
}