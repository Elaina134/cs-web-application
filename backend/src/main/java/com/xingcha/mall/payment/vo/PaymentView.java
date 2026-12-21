package com.xingcha.mall.payment.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 支付结果视图。
 */
public record PaymentView(
        String paymentNo,
        String orderNo,
        BigDecimal amount,
        String method,
        BigDecimal balanceAfter,
        String paidAt
) {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static PaymentView of(String paymentNo, String orderNo, BigDecimal amount,
                                 BigDecimal balanceAfter, LocalDateTime paidAt) {
        return new PaymentView(
                paymentNo,
                orderNo,
                amount,
                "星槎钱包",
                balanceAfter,
                paidAt == null ? null : paidAt.format(TIME_FORMAT)
        );
    }
}
