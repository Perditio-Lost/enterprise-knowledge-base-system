package cn.edu.zjut.kbs.dto;

import lombok.Data;

@Data
public class PendingFileRequest {
    private String id;
    private String num;
    private String title;
    private String keywords;
    private String uploader;
    private String uploadedAt;
    private String originalFilename;
    private String tags;
    private String content;
    
    // 构造函数
    public PendingFileRequest() {}
    
    public PendingFileRequest(String id, String num, String title, String keywords,
                              String uploader, String uploadedAt, String originalFilename,
                              String tags, String content) {
        this.id = id;
        this.num = num;
        this.title = title;
        this.keywords = keywords;
        this.uploader = uploader;
        this.uploadedAt = uploadedAt;
        this.originalFilename = originalFilename;
        this.tags = tags;
        this.content = content;
    }
}