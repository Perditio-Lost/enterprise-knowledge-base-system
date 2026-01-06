package cn.edu.zjut.kbs.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {
    
    Integer fileUpload(MultipartFile file, String username, String title, String tags, String keywords) throws Exception;
}