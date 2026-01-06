package cn.edu.zjut.kbs.review;

import org.springframework.stereotype.Component;

/**
 * 评论参数验证器
 */
@Component
public class ReviewValidator {
    
    /**
     * 验证添加评论的参数
     */
    public void validateAddParams(Integer kbId, String person, String content) {
        if (kbId == null || person == null || content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论参数不完整");
        }
    }
    
    /**
     * 验证评论内容
     */
    public void validateContent(String content) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("评论内容不能为空");
        }
    }
}
