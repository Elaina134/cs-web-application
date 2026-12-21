package com.xingcha.mall.cart.vo;

import java.math.BigDecimal;

/**
 * 购物车商品项视图。
 */
public record CartItemView(
        Long itemId,
        Long productId,
        String name,
        String subtitle,
        String coverImage,
        String subCategoryName,
        BigDecimal price,
        Integer stock,
        String status,
        Integer quantity,
        BigDecimal subtotal
) {
}
