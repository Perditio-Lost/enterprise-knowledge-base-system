package cn.edu.zjut.kbs.dto.knowledge;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * 知识库详情 DTO
 * 包含上传者用户名等额外信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeDetailRequest {
    private Integer id;
    private String num;
    private String title;
    private String[] tags;
    private String keywords;
    private Integer uploaderId;
    private String uploader; // 上传者用户名
    private OffsetDateTime uploadedAt;
    private OffsetDateTime updatedAt;
    private Integer views;
    private Integer favorites;
    private List<String> fileUrls; // 文件URL列表
}
