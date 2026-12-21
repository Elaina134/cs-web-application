package com.xingcha.mall.cart.vo;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车视图。
 */
public record CartView(
        List<CartItemView> items,
        int totalQuantity,
        BigDecimal totalAmount
) {
}
