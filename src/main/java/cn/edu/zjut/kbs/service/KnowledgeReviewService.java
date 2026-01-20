package cn.edu.zjut.kbs.service;

import cn.edu.zjut.kbs.dto.knowledge.KnowledgeWithCommentsResponse;
import cn.edu.zjut.kbs.entity.Review;

/**
 * 知识点评论服务接口
 * 用于普通用户查看知识点评论、发表评论、管理自己的评论
 */
public interface KnowledgeReviewService {
    
    /**
     * 获取知识点及其所有评论（带编辑权限信息）
     */
    KnowledgeWithCommentsResponse getKnowledgeWithComments(Integer kbId);
    
    /**
     * 添加评论（自动获取当前用户）
     */
    Review addComment(Integer kbId, String content);
    
    /**
     * 更新评论（需验证是本人且在3分钟内）
     */
    Review updateComment(Integer id, String content);
    
    /**
     * 删除评论（需验证是本人）
     */
    boolean deleteComment(Integer id);
}
