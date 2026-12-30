package com.xingcha.mall.report.vo;

import java.util.List;

/**
 * 销售统计报表。
 */
public record SalesReportView(
        String startDate,
        String endDate,
        SalesMetricsView metrics,
        List<DailySalesView> trend,
        List<CategorySalesView> categories,
        List<TopProductView> topProducts
) {
}
