package com.xingcha.mall.order.service;

import com.xingcha.mall.cart.mapper.CartItemMapper;
import com.xingcha.mall.cart.vo.CartCheckoutItem;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.order.constant.OrderStatus;
import com.xingcha.mall.order.dto.CreateOrderRequest;
import com.xingcha.mall.order.entity.Order;
import com.xingcha.mall.order.entity.OrderItem;
import com.xingcha.mall.order.mapper.OrderMapper;
import com.xingcha.mall.order.vo.OrderView;
import com.xingcha.mall.order.vo.OrderViewFactory;
import com.xingcha.mall.product.mapper.ProductMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 订单创建、查询与状态处理。
 */
@Service
public class OrderService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrderMapper orderMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public OrderService(OrderMapper orderMapper, CartItemMapper cartItemMapper, ProductMapper productMapper) {
        this.orderMapper = orderMapper;
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView create(Long userId, CreateOrderRequest request) {
        String requestId = request.requestId().trim();
        Order existing = orderMapper.findByRequestId(requestId);
        if (existing != null) {
            if (!existing.getUserId().equals(userId)) {
                throw new BusinessException(409, "请求编号已被使用");
            }
            return buildView(existing);
        }

        List<CartCheckoutItem> cartItems = cartItemMapper.findCheckoutItems(userId);
        if (cartItems.isEmpty()) {
            throw new BusinessException(400, "购物车为空");
        }

        int itemCount = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartCheckoutItem cartItem : cartItems) {
            if (!"ON_SALE".equals(cartItem.status())) {
                throw new BusinessException(400, "商品已下架：" + cartItem.productName());
            }
            if (cartItem.stock() == null || cartItem.stock() < cartItem.quantity()) {
                throw new BusinessException(400, "库存不足：" + cartItem.productName());
            }
            BigDecimal subtotal = cartItem.unitPrice()
                    .multiply(BigDecimal.valueOf(cartItem.quantity()))
                    .setScale(2, RoundingMode.HALF_UP);
            itemCount += cartItem.quantity();
            totalAmount = totalAmount.add(subtotal);

            OrderItem item = new OrderItem();
            item.setProductId(cartItem.productId());
            item.setProductName(cartItem.productName());
            item.setProductImage(cartItem.productImage());
            item.setCategoryId(cartItem.topCategoryId());
            item.setCategoryName(cartItem.topCategoryName());
            item.setUnitPrice(cartItem.unitPrice());
            item.setQuantity(cartItem.quantity());
            item.setSubtotal(subtotal);
            orderItems.add(item);
        }

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setRequestId(requestId);
        order.setUserId(userId);
        order.setStatus(OrderStatus.PENDING_PAYMENT);
        order.setTotalAmount(totalAmount.setScale(2, RoundingMode.HALF_UP));
        order.setItemCount(itemCount);
        order.setRecipientName(request.recipientName().trim());
        order.setRecipientPhone(request.recipientPhone().trim());
        order.setShippingAddress(request.shippingAddress().trim());

        try {
            orderMapper.insert(order);
        } catch (DuplicateKeyException ex) {
            Order duplicated = orderMapper.findByRequestId(requestId);
            if (duplicated != null && duplicated.getUserId().equals(userId)) {
                return buildView(duplicated);
            }
            throw new BusinessException(409, "订单提交冲突，请重试");
        }

        for (int i = 0; i < orderItems.size(); i++) {
            OrderItem item = orderItems.get(i);
            CartCheckoutItem cartItem = cartItems.get(i);
            int updated = productMapper.decreaseStock(item.getProductId(), item.getQuantity());
            if (updated == 0) {
                throw new BusinessException(400, "库存不足：" + item.getProductName());
            }
            item.setOrderId(order.getId());
        }
        orderMapper.insertItems(orderItems);
        cartItemMapper.deleteByIds(userId, cartItems.stream().map(CartCheckoutItem::cartItemId).toList());

        Order saved = orderMapper.findByOrderNo(order.getOrderNo());
        return OrderViewFactory.toView(saved, orderItems);
    }

    public PageResult<OrderView> list(Long userId, String status, int page, int size) {
        String normalizedStatus = normalizeStatus(status);
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        long total = orderMapper.countByUserId(userId, normalizedStatus);
        if (total == 0) {
            return new PageResult<>(List.of(), 0, safePage, safeSize);
        }

        List<OrderView> list = orderMapper
                .findPageByUserId(userId, normalizedStatus, (safePage - 1) * safeSize, safeSize)
                .stream()
                .map(this::buildView)
                .toList();
        return new PageResult<>(list, total, safePage, safeSize);
    }

    public OrderView detail(Long userId, String orderNo) {
        Order order = orderMapper.findByOrderNoAndUserId(orderNo, userId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        return buildView(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView cancel(Long userId, String orderNo) {
        Order order = orderMapper.findByOrderNoAndUserIdForUpdate(orderNo, userId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (OrderStatus.CANCELLED.equals(order.getStatus())) {
            return buildView(order);
        }
        if (!OrderStatus.PENDING_PAYMENT.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单不可取消");
        }

        List<OrderItem> items = orderMapper.findItemsByOrderId(order.getId());
        int updated = orderMapper.markCancelled(orderNo, "用户取消", LocalDateTime.now());
        if (updated == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        restoreStock(items);
        return buildView(orderMapper.findByOrderNo(orderNo));
    }

    @Transactional(rollbackFor = Exception.class)
    public OrderView confirmReceipt(Long userId, String orderNo) {
        Order order = orderMapper.findByOrderNoAndUserIdForUpdate(orderNo, userId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (OrderStatus.COMPLETED.equals(order.getStatus())) {
            return buildView(order);
        }
        if (!OrderStatus.SHIPPED.equals(order.getStatus())) {
            throw new BusinessException(400, "当前订单不可确认收货");
        }

        int updated = orderMapper.markCompleted(orderNo, LocalDateTime.now());
        if (updated == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }
        return buildView(orderMapper.findByOrderNo(orderNo));
    }

    public void restoreStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            productMapper.increaseStock(item.getProductId(), item.getQuantity());
        }
    }

    public OrderView buildView(Order order) {
        return OrderViewFactory.toView(order, orderMapper.findItemsByOrderId(order.getId()));
    }

    public String normalizeStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return null;
        }
        String value = status.trim().toUpperCase();
        if (!OrderStatus.ALL.contains(value)) {
            throw new BusinessException(400, "订单状态不正确");
        }
        return value;
    }

    private String generateOrderNo() {
        String date = LocalDate.now().format(DATE_FORMAT);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 22);
        return "XC" + date + random;
    }
}
