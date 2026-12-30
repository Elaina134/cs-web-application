package com.xingcha.mall.admin.service;

import com.xingcha.mall.admin.dto.ShipOrderRequest;
import com.xingcha.mall.admin.vo.AdminOrderSummary;
import com.xingcha.mall.admin.vo.AdminOrderView;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.mail.service.MailService;
import com.xingcha.mall.order.constant.OrderStatus;
import com.xingcha.mall.order.entity.Order;
import com.xingcha.mall.order.entity.OrderItem;
import com.xingcha.mall.order.mapper.OrderMapper;
import com.xingcha.mall.order.service.OrderService;
import com.xingcha.mall.order.vo.OrderViewFactory;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 管理端订单处理。
 */
@Service
public class AdminOrderService {

    private static final int MAX_PAGE_SIZE = 50;

    private final OrderMapper orderMapper;
    private final OrderService orderService;
    private final UserMapper userMapper;
    private final MailService mailService;

    public AdminOrderService(OrderMapper orderMapper, OrderService orderService,
                             UserMapper userMapper, MailService mailService) {
        this.orderMapper = orderMapper;
        this.orderService = orderService;
        this.userMapper = userMapper;
        this.mailService = mailService;
    }

    public PageResult<AdminOrderSummary> list(String status, String keyword,
                                              LocalDate startDate, LocalDate endDate,
                                              int page, int size) {
        String normalizedStatus = orderService.normalizeStatus(status);
        String normalizedKeyword = StringUtils.hasText(keyword) ? keyword.trim() : null;
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(400, "开始日期不能晚于结束日期");
        }
        LocalDateTime startTime = startDate == null ? null : startDate.atStartOfDay();
        LocalDateTime endTime = endDate == null ? null : endDate.plusDays(1).atStartOfDay();
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        long total = orderMapper.countForAdmin(
                normalizedStatus, normalizedKeyword, startTime, endTime);
        if (total == 0) {
            return new PageResult<>(List.of(), 0, safePage, safeSize);
        }
        List<AdminOrderSummary> list = orderMapper.findPageForAdmin(
                normalizedStatus,
                normalizedKeyword,
                startTime,
                endTime,
                (safePage - 1) * safeSize,
                safeSize
        );
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public AdminOrderView detail(String orderNo) {
        Order order = orderMapper.findByOrderNo(orderNo);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return buildView(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminOrderView ship(String orderNo, ShipOrderRequest request) {
        Order order = orderMapper.findByOrderNoForUpdate(orderNo);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (OrderStatus.SHIPPED.equals(order.getStatus())
                || OrderStatus.COMPLETED.equals(order.getStatus())) {
            return buildView(order);
        }
        if (!OrderStatus.PAID.equals(order.getStatus())) {
            throw new BusinessException(400, "仅已支付订单可以发货");
        }

        int updated = orderMapper.markShipped(
                orderNo,
                request.shippingCompany().trim(),
                request.trackingNo().trim(),
                LocalDateTime.now()
        );
        if (updated == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }

        Order shipped = orderMapper.findByOrderNo(orderNo);
        List<OrderItem> items = orderMapper.findItemsByOrderId(order.getId());
        User user = userMapper.findById(order.getUserId());
        mailService.enqueueShipment(shipped, items, user);
        return buildView(shipped);
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminOrderView cancel(String orderNo) {
        Order order = orderMapper.findByOrderNoForUpdate(orderNo);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (OrderStatus.CANCELLED.equals(order.getStatus())) {
            return buildView(order);
        }
        if (!OrderStatus.PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException(400, "仅待支付订单可以取消");
        }

        List<OrderItem> items = orderMapper.findItemsByOrderId(order.getId());
        int updated = orderMapper.markCancelled(orderNo, "管理员取消", LocalDateTime.now());
        if (updated == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        orderService.restoreStock(items);
        return buildView(orderMapper.findByOrderNo(orderNo));
    }

    private AdminOrderView buildView(Order order) {
        List<OrderItem> items = orderMapper.findItemsByOrderId(order.getId());
        User buyer = userMapper.findById(order.getUserId());
        return OrderViewFactory.toAdminView(order, items, buyer);
    }
}
