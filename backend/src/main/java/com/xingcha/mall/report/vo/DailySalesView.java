package com.xingcha.mall.report.vo;

import java.math.BigDecimal;

/**
 * 每日销售趋势。
 */
public record DailySalesView(
        String saleDate,
        BigDecimal salesAmount,
        long orderCount,
        long itemQuantity
) {
}
