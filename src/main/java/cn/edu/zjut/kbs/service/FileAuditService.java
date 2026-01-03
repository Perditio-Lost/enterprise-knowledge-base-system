package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.PendingFileRequest;
import java.util.List;

public interface FileAuditService {
    
    boolean fileAudit(Integer fileId, String status);
    
    List<String> getPendingAuditFiles();
    
    List<PendingFileRequest> getPendingAuditFilesDetailed();
}