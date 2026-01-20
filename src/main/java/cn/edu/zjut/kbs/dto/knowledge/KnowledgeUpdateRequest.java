package cn.edu.zjut.kbs.dto.knowledge;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识更新请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeUpdateRequest {
    private Integer id;
    private String title;
    private String[] tags;
    private String keywords;
}
