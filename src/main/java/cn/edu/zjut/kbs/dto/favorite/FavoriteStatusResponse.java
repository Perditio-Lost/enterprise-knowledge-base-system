package cn.edu.zjut.kbs.dto.favorite;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏状态响应 DTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteStatusResponse {
    @JsonProperty("isFavorited")
    private boolean isFavorited;
    private long favoriteCount;
}
