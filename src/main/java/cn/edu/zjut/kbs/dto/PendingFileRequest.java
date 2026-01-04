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
    private String contentCorrected;  // 纠错后内容
    private String contentPinyin;     // 拼音内容
    private String contentPinyinShort; // 首字母拼音内容
    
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
    
    public PendingFileRequest(String id, String num, String title, String keywords,
                              String uploader, String uploadedAt, String originalFilename,
                              String tags, String content, String contentCorrected,
                              String contentPinyin, String contentPinyinShort) {
        this.id = id;
        this.num = num;
        this.title = title;
        this.keywords = keywords;
        this.uploader = uploader;
        this.uploadedAt = uploadedAt;
        this.originalFilename = originalFilename;
        this.tags = tags;
        this.content = content;
        this.contentCorrected = contentCorrected;
        this.contentPinyin = contentPinyin;
        this.contentPinyinShort = contentPinyinShort;
    }
}