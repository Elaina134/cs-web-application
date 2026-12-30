package com.xingcha.mall.report.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.report.service.ReportService;
import com.xingcha.mall.report.vo.SalesReportView;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 管理端销售统计接口。
 */
@RestController
@RequestMapping("/api/admin/stats")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public ApiResponse<SalesReportView> sales(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ApiResponse.ok(reportService.report(startDate, endDate));
    }
}
