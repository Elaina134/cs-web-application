package com.xingcha.mall.cart.vo;

import java.math.BigDecimal;

/**
 * 下单前读取的购物车商品快照。
 */
public record CartCheckoutItem(
        Long cartItemId,
        Long productId,
        String productName,
        String productImage,
        BigDecimal unitPrice,
        Integer stock,
        String status,
        Integer quantity,
        Long topCategoryId,
        String topCategoryName
) {
}
