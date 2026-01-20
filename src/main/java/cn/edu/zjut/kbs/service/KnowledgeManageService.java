package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.knowledge.KnowledgeDetailRequest;
import cn.edu.zjut.kbs.dto.knowledge.KnowledgeUpdateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface KnowledgeManageService {
    
    /**
     * 获取所有知识列表（包含上传者信息）
     */
    List<KnowledgeDetailRequest> getAllKnowledge();
    
    /**
     * 更新知识信息（提交审核）
     */
    void updateKnowledge(KnowledgeUpdateRequest request, Integer userId);
    
    /**
     * 更新文件（覆盖现有文件）
     */
    String updateFile(Integer kbId, String fileUrl, MultipartFile newFile) throws Exception;
    
    /**
     * 添加文件（新增文件URL）
     */
    String addFile(Integer kbId, MultipartFile file) throws Exception;
    
    /**
     * 删除知识（包括相关文件、数据库记录、索引）
     */
    void deleteKnowledge(Integer kbId) throws Exception;
}
