package com.xingcha.mall.order.mapper;

import com.xingcha.mall.admin.vo.AdminOrderSummary;
import com.xingcha.mall.order.entity.Order;
import com.xingcha.mall.order.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单数据访问。
 */
@Mapper
public interface OrderMapper {

    int insert(Order order);

    int insertItems(@Param("items") List<OrderItem> items);

    Order findByOrderNo(@Param("orderNo") String orderNo);

    Order findByRequestId(@Param("requestId") String requestId);

    Order findByOrderNoForUpdate(@Param("orderNo") String orderNo);

    Order findByOrderNoAndUserId(@Param("orderNo") String orderNo,
                                 @Param("userId") Long userId);

    Order findByOrderNoAndUserIdForUpdate(@Param("orderNo") String orderNo,
                                          @Param("userId") Long userId);

    long countByUserId(@Param("userId") Long userId,
                       @Param("status") String status);

    List<Order> findPageByUserId(@Param("userId") Long userId,
                                 @Param("status") String status,
                                 @Param("offset") int offset,
                                 @Param("limit") int limit);

    List<OrderItem> findItemsByOrderId(@Param("orderId") Long orderId);

    int markPaid(@Param("orderNo") String orderNo,
                 @Param("paymentNo") String paymentNo,
                 @Param("paidAt") LocalDateTime paidAt);

    int markCancelled(@Param("orderNo") String orderNo,
                      @Param("cancelReason") String cancelReason,
                      @Param("cancelledAt") LocalDateTime cancelledAt);

    int markShipped(@Param("orderNo") String orderNo,
                    @Param("shippingCompany") String shippingCompany,
                    @Param("trackingNo") String trackingNo,
                    @Param("shippedAt") LocalDateTime shippedAt);

    int markCompleted(@Param("orderNo") String orderNo,
                      @Param("completedAt") LocalDateTime completedAt);

    long countForAdmin(@Param("status") String status,
                       @Param("keyword") String keyword,
                       @Param("startTime") LocalDateTime startTime,
                       @Param("endTime") LocalDateTime endTime);

    List<AdminOrderSummary> findPageForAdmin(@Param("status") String status,
                                             @Param("keyword") String keyword,
                                             @Param("startTime") LocalDateTime startTime,
                                             @Param("endTime") LocalDateTime endTime,
                                             @Param("offset") int offset,
                                             @Param("limit") int limit);
}
