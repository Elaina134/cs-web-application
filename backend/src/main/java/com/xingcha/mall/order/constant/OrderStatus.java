package com.xingcha.mall.order.constant;

import java.util.Set;

/**
 * 订单状态。
 */
public final class OrderStatus {

    public static final String PENDING_PAYMENT = "PENDING_PAYMENT";
    public static final String PAID = "PAID";
    public static final String SHIPPED = "SHIPPED";
    public static final String COMPLETED = "COMPLETED";
    public static final String CANCELLED = "CANCELLED";

    public static final Set<String> ALL = Set.of(
            PENDING_PAYMENT, PAID, SHIPPED, COMPLETED, CANCELLED
    );

    private OrderStatus() {
    }
}
