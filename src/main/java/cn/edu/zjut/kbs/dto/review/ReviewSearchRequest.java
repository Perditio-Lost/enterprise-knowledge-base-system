package cn.edu.zjut.kbs.dto.review;

import lombok.Data;

@Data
public class ReviewSearchRequest {
    private Integer kbId;
    private String keyword; // 搜索关键字（可以是评价人或内容）
    private String searchType; // 搜索类型：person 或 context
}
