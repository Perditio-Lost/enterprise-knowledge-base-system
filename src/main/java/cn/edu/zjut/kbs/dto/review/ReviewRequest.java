package cn.edu.zjut.kbs.dto.review;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ReviewRequest {
    private Integer kbId;
    private String person; // 评价人
    private String context; // 评价内容
    private LocalDate reviewDate; // 评价日期（可选，不传则使用当前日期）
}
