package cn.edu.zjut.kbs.dto.knowledge;

import cn.edu.zjut.kbs.entity.Review;
import cn.edu.zjut.kbs.entity.KnowledgeBase;
import lombok.Data;
import java.util.List;

@Data
public class KnowledgeWithCommentsResponse {
    private KnowledgeBase knowledgeBase;
    private String content;
    private Long commentCount;
    private List<CommentInfo> comments;
    
    @Data
    public static class CommentInfo {
        private Integer id;
        private Integer accountId;  // 用户ID，用于判断是否可编辑
        private String username;
        private String fullName;    // 完整姓名
        private String avatarUrl;   // 头像地址
        private String content;
        private String createdAt;
        private Boolean canEdit;
        private Long remainingSeconds;
        
        public static CommentInfo fromReview(Review review, Integer accountId, String fullName, String avatarUrl, boolean canEdit, long remainingSeconds) {
            CommentInfo info = new CommentInfo();
            info.setId(review.getId());
            info.setAccountId(accountId);
            info.setUsername(review.getPerson());
            info.setFullName(fullName);
            info.setAvatarUrl(avatarUrl);
            info.setContent(review.getContext());
            info.setCreatedAt(review.getCreatedAt().toString());
            info.setCanEdit(canEdit);
            info.setRemainingSeconds(remainingSeconds);
            return info;
        }
    }
}
