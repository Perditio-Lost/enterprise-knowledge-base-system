package cn.edu.zjut.kbs.dto.file;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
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
    
    // 简化构造函数
    public PendingFileRequest(String id, String num, String title, String keywords,
                              String uploader, String uploadedAt, String originalFilename,
                              String tags, String content) {
        this(id, num, title, keywords, uploader, uploadedAt, originalFilename, 
             tags, content, null, null, null);
    }
}
