package com.xingcha.mall.order.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 订单视图。
 */
public record OrderView(
        String orderNo,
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
