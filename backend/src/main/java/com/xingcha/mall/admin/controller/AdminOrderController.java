package com.xingcha.mall.admin.controller;

import com.xingcha.mall.admin.dto.ShipOrderRequest;
import com.xingcha.mall.admin.service.AdminOrderService;
import com.xingcha.mall.admin.vo.AdminOrderSummary;
import com.xingcha.mall.admin.vo.AdminOrderView;
import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.api.PageResult;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * 管理端订单接口。
 */
@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    @GetMapping
    public ApiResponse<PageResult<AdminOrderSummary>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(adminOrderService.list(
                status, keyword, startDate, endDate, page, size));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<AdminOrderView> detail(@PathVariable String orderNo) {
        return ApiResponse.ok(adminOrderService.detail(orderNo));
    }

    @PostMapping("/{orderNo}/ship")
    public ApiResponse<AdminOrderView> ship(@PathVariable String orderNo,
                                            @Valid @RequestBody ShipOrderRequest body) {
        return ApiResponse.ok(adminOrderService.ship(orderNo, body));
    }

    @PostMapping("/{orderNo}/cancel")
    public ApiResponse<AdminOrderView> cancel(@PathVariable String orderNo) {
        return ApiResponse.ok(adminOrderService.cancel(orderNo));
    }
}
