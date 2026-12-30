package com.xingcha.mall.report.service;

import com.xingcha.mall.category.entity.Category;
import com.xingcha.mall.category.mapper.CategoryMapper;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.report.mapper.ReportMapper;
import com.xingcha.mall.report.vo.CategorySalesView;
import com.xingcha.mall.report.vo.DailySalesView;
import com.xingcha.mall.report.vo.SalesMetricsView;
import com.xingcha.mall.report.vo.SalesReportView;
import com.xingcha.mall.report.vo.TopProductView;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 销售统计报表。
 */
@Service
public class ReportService {

    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final int DEFAULT_DAYS = 30;
    private static final int MAX_RANGE_DAYS = 366;

    private final ReportMapper reportMapper;
    private final CategoryMapper categoryMapper;

    public ReportService(ReportMapper reportMapper, CategoryMapper categoryMapper) {
        this.reportMapper = reportMapper;
        this.categoryMapper = categoryMapper;
    }

    public SalesReportView report(LocalDate requestedStart, LocalDate requestedEnd) {
        LocalDate today = LocalDate.now(ZONE);
        LocalDate endDate = requestedEnd != null ? requestedEnd : today;
        LocalDate startDate;
        if (requestedStart != null) {
            startDate = requestedStart;
        } else if (requestedEnd != null) {
            startDate = endDate.minusDays(DEFAULT_DAYS - 1L);
        } else {
            startDate = endDate.minusDays(DEFAULT_DAYS - 1L);
        }
        if (startDate.isAfter(endDate)) {
            throw new BusinessException(400, "开始日期不能晚于结束日期");
        }
        if (ChronoUnit.DAYS.between(startDate, endDate) + 1 > MAX_RANGE_DAYS) {
            throw new BusinessException(400, "日期范围不能超过 366 天");
        }

        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.plusDays(1).atStartOfDay();

        SalesMetricsView metrics = reportMapper.selectMetrics(startTime, endTime);
        if (metrics == null) {
            metrics = new SalesMetricsView(BigDecimal.ZERO, 0, 0, BigDecimal.ZERO);
        }

        Map<String, DailySalesView> dailyByDate = new HashMap<>();
        for (DailySalesView daily : reportMapper.selectDailySales(startTime, endTime)) {
            dailyByDate.put(daily.saleDate(), daily);
        }
        List<DailySalesView> trend = new ArrayList<>();
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            String key = date.format(DATE_FORMATTER);
            DailySalesView daily = dailyByDate.get(key);
            trend.add(daily != null
                    ? daily
                    : new DailySalesView(key, BigDecimal.ZERO, 0, 0));
        }

        List<CategorySalesView> categorySales = new ArrayList<>(
                reportMapper.selectCategorySales(startTime, endTime));
        Map<Long, CategorySalesView> categoryById = new HashMap<>();
        for (CategorySalesView item : categorySales) {
            categoryById.put(item.categoryId(), item);
        }
        List<Category> topCategories = categoryMapper.findEnabled().stream()
                .filter(category -> Integer.valueOf(1).equals(category.getLevel()))
                .toList();
        for (Category category : topCategories) {
            if (!categoryById.containsKey(category.getId())) {
                categorySales.add(new CategorySalesView(
                        category.getId(), category.getName(), BigDecimal.ZERO, 0, 0));
            }
        }
        categorySales.sort((left, right) ->
                right.salesAmount().compareTo(left.salesAmount()));

        List<TopProductView> topProducts = reportMapper.selectTopProducts(startTime, endTime);

        return new SalesReportView(
                startDate.format(DATE_FORMATTER),
                endDate.format(DATE_FORMATTER),
                metrics,
                trend,
                categorySales,
                topProducts
        );
    }
}
