package com.xingcha.mall.report.vo;

import java.math.BigDecimal;

/**
 * 一级分类销售汇总。
 */
public record CategorySalesView(
        Long categoryId,
        String categoryName,
        BigDecimal salesAmount,
        long itemQuantity,
        long orderCount
) {
}
