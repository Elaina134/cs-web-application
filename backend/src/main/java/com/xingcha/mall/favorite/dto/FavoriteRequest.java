package com.xingcha.mall.favorite.dto;

import jakarta.validation.constraints.NotNull;

/**
 * 收藏商品请求。
 */
public record FavoriteRequest(
        @NotNull(message = "商品 ID 不能为空")
        Long productId
) {
}
