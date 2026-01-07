package cn.edu.zjut.kbs.dto.favorite;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏请求 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteRequest {
    private Integer kbId;
}
