package cn.edu.zjut.kbs.dto;

import lombok.Data;

/**
 * 搜索结果DTO
 */
@Data
public class SearchResult {
    private Integer kbId;
    private String num; // 知识库编号
    private String title; // 标题
    private String content; // 内容摘要
    private String uploader; // 上传者
    private String uploadedAt; // 上传时间
    private String keywords; // 关键词
    private String tags; // 标签
    private String fileType; // 文件类型
    private String fileUrl; // 文件URL
    private Integer views; // 浏览次数
    private Integer favorites; // 收藏次数
}