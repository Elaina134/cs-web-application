package com.xingcha.mall.admin.vo;

import java.math.BigDecimal;

/**
 * 管理端订单列表项。
 */
public record AdminOrderSummary(
        String orderNo,
        Long userId,
        String buyerUsername,
        String buyerEmail,
        String status,
        BigDecimal totalAmount,
        Integer itemCount,
        String recipientName,
        String createdAt
) {
}
