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
        private String username;
        private String content;
        private String createdAt;
        private Boolean canEdit;
        private Long remainingSeconds;
        
        public static CommentInfo fromReview(Review review, boolean canEdit, long remainingSeconds) {
            CommentInfo info = new CommentInfo();
            info.setId(review.getId());
            info.setUsername(review.getPerson());
            info.setContent(review.getContext());
            info.setCreatedAt(review.getCreatedAt().toString());
            info.setCanEdit(canEdit);
            info.setRemainingSeconds(remainingSeconds);
            return info;
        }
    }
}
