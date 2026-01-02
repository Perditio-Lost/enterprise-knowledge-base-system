package cn.edu.zjut.kbs.dto;

public class KnowledgeSourceResponse {
    private String title;
    private String uploader;
    private String content;

    public KnowledgeSourceResponse() {}

    public KnowledgeSourceResponse(String title, String uploader, String content) {
        this.title = title;
        this.uploader = uploader;
        this.content = content;
    }

    // --- 手动添加 Getter/Setter ---
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getUploader() { return uploader; }
    public void setUploader(String uploader) { this.uploader = uploader; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}