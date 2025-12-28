package cn.edu.zjut.kbs.service;

import java.util.List;

public interface VectorStorageService {
    /**
     * 处理文件上传：切分文本 -> 向量化 -> 存入 vector_sections 表
     * @param kbId 知识库ID
     * @param fullText 解析后的完整文本
     */
    void handleFileUpload(Long kbId, String fullText);
}