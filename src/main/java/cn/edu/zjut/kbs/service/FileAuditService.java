package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.file.PendingFileRequest;

import java.io.IOException;
import java.util.List;

public interface FileAuditService {
    
    boolean fileAudit(Integer fileId, String status) throws IOException;
    
    List<String> getPendingAuditFiles();
    
    List<PendingFileRequest> getPendingAuditFilesDetailed();
}