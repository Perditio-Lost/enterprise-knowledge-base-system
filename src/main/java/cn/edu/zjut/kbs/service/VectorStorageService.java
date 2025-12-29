package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.entity.VectorSection;
import java.util.List;

public interface VectorStorageService {
    // 1. 确保定义了 search 方法，且参数类型为 (String, int)
    List<VectorSection> search(String queryText, int topK);

    // 2. 之前已有的文件处理方法
    void handleFileUpload(Long kbId, String fullText);
}