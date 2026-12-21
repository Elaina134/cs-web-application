package com.xingcha.mall.admin.vo;

import com.xingcha.mall.order.vo.OrderItemView;

import java.math.BigDecimal;
import java.util.List;

/**
 * 管理端订单详情。
 */
public record AdminOrderView(
        String orderNo,
        Long userId,
        String buyerUsername,
        String buyerEmail,
        String status,
        BigDecimal totalAmount,
        Integer itemCount,
        String recipientName,
        String recipientPhone,
        String shippingAddress,
        String paymentMethod,
        String paymentNo,
        String shippingCompany,
        String trackingNo,
        String createdAt,
        String paidAt,
        String shippedAt,
        String completedAt,
        String cancelledAt,
        String cancelReason,
        List<OrderItemView> items
) {
}
