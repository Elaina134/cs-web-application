package com.xingcha.mall.report.vo;

import java.math.BigDecimal;

/**
 * 销售指标。
 */
public record SalesMetricsView(
        BigDecimal salesAmount,
        long orderCount,
        long itemQuantity,
        BigDecimal averageOrderValue
) {
}
