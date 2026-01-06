package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.entity.Review;

public interface KnowledgeCommentService {
    
    Review addComment(Integer kbId, String username, String content);
    
    Review updateComment(Integer id, String content);
    
    boolean deleteComment(Integer id);
    
    KnowledgeWithCommentsResponse getKnowledgeWithComments(Integer kbId);
}
