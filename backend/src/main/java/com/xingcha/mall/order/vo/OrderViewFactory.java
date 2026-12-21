package com.xingcha.mall.order.vo;

import com.xingcha.mall.admin.vo.AdminOrderView;
import com.xingcha.mall.order.entity.Order;
import com.xingcha.mall.order.entity.OrderItem;
import com.xingcha.mall.user.entity.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 订单视图转换。
 */
public final class OrderViewFactory {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private OrderViewFactory() {
    }

    public static OrderView toView(Order order, List<OrderItem> items) {
        return new OrderView(
                order.getOrderNo(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getItemCount(),
                order.getRecipientName(),
                order.getRecipientPhone(),
                order.getShippingAddress(),
                "星槎钱包",
                order.getPaymentNo(),
                order.getShippingCompany(),
                order.getTrackingNo(),
                format(order.getCreatedAt()),
                format(order.getPaidAt()),
                format(order.getShippedAt()),
                format(order.getCompletedAt()),
                format(order.getCancelledAt()),
                order.getCancelReason(),
                items.stream().map(OrderViewFactory::toItemView).toList()
        );
    }

    public static AdminOrderView toAdminView(Order order, List<OrderItem> items, User buyer) {
        return new AdminOrderView(
                order.getOrderNo(),
                order.getUserId(),
                buyer == null ? null : buyer.getUsername(),
                buyer == null ? null : buyer.getEmail(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getItemCount(),
                order.getRecipientName(),
                order.getRecipientPhone(),
                order.getShippingAddress(),
                "星槎钱包",
                order.getPaymentNo(),
                order.getShippingCompany(),
                order.getTrackingNo(),
                format(order.getCreatedAt()),
                format(order.getPaidAt()),
                format(order.getShippedAt()),
                format(order.getCompletedAt()),
                format(order.getCancelledAt()),
                order.getCancelReason(),
                items.stream().map(OrderViewFactory::toItemView).toList()
        );
    }

    public static OrderItemView toItemView(OrderItem item) {
        return new OrderItemView(
                item.getProductId(),
                item.getProductName(),
                item.getProductImage(),
                item.getCategoryId(),
                item.getCategoryName(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
        );
    }

    private static String format(LocalDateTime time) {
        return time == null ? null : time.format(TIME_FORMAT);
    }
}
