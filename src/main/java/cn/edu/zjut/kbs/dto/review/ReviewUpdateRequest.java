package cn.edu.zjut.kbs.dto.review;

import lombok.Data;
import java.time.LocalDate;

@Data
public class ReviewUpdateRequest {
    private Integer id;
    private String context; // 评价内容
    private LocalDate reviewDate; // 评价日期（可选）
}
