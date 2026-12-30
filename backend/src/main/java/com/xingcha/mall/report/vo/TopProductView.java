package com.xingcha.mall.report.vo;

import java.math.BigDecimal;

/**
 * 热销商品汇总。
 */
public record TopProductView(
        Long productId,
        String productName,
        String productImage,
        BigDecimal salesAmount,
        long itemQuantity,
        long orderCount
) {
}
