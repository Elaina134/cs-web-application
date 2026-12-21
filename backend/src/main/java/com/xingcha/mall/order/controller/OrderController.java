package com.xingcha.mall.order.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.security.SessionUser;
import com.xingcha.mall.order.dto.CreateOrderRequest;
import com.xingcha.mall.order.service.OrderService;
import com.xingcha.mall.order.vo.OrderView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 顾客订单接口。
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public ApiResponse<PageResult<OrderView>> list(@RequestParam(required = false) String status,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "10") int size,
                                                   HttpServletRequest request) {
        Long userId = SessionUser.requireUserId(request);
        return ApiResponse.ok(orderService.list(userId, status, page, size));
    }

    @GetMapping("/{orderNo}")
    public ApiResponse<OrderView> detail(@PathVariable String orderNo,
                                         HttpServletRequest request) {
        Long userId = SessionUser.requireUserId(request);
        return ApiResponse.ok(orderService.detail(userId, orderNo));
    }

    @PostMapping
    public ApiResponse<OrderView> create(@Valid @RequestBody CreateOrderRequest body,
                                         HttpServletRequest request) {
        Long userId = SessionUser.requireUserId(request);
        return ApiResponse.ok(orderService.create(userId, body));
    }

    @PostMapping("/{orderNo}/cancel")
    public ApiResponse<OrderView> cancel(@PathVariable String orderNo,
                                         HttpServletRequest request) {
        Long userId = SessionUser.requireUserId(request);
        return ApiResponse.ok(orderService.cancel(userId, orderNo));
    }

    @PostMapping("/{orderNo}/confirm")
    public ApiResponse<OrderView> confirmReceipt(@PathVariable String orderNo,
                                                 HttpServletRequest request) {
        Long userId = SessionUser.requireUserId(request);
        return ApiResponse.ok(orderService.confirmReceipt(userId, orderNo));
    }
}
