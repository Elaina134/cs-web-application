package com.xingcha.mall.order.vo;

import java.math.BigDecimal;

/**
 * 订单商品项视图。
 */
public record OrderItemView(
        Long productId,
        String productName,
        String productImage,
        Long categoryId,
        String categoryName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal subtotal
) {
}
