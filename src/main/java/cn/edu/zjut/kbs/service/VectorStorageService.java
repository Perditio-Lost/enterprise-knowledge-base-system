package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.VectorSection;
import java.util.List;

public interface VectorStorageService {
    // 1. 全局搜索
    List<VectorSection> search(String queryText, int topK);
    
    // 2. 按知识ID搜索（只搜索指定知识的内容）
    List<VectorSection> searchByKbId(Integer kbId, String queryText, int topK);

    // 3. 文件上传处理
    void handleFileUpload(Long kbId, String fullText);
}