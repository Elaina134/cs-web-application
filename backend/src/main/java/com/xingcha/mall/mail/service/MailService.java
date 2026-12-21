package com.xingcha.mall.mail.service;

import com.xingcha.mall.mail.entity.EmailLog;
import com.xingcha.mall.mail.event.EmailCreatedEvent;
import com.xingcha.mall.mail.mapper.EmailLogMapper;
import com.xingcha.mall.order.entity.Order;
import com.xingcha.mall.order.entity.OrderItem;
import com.xingcha.mall.user.entity.User;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 邮件记录写入与事件发布。
 */
@Service
public class MailService {

    private final EmailLogMapper emailLogMapper;
    private final ApplicationEventPublisher eventPublisher;

    public MailService(EmailLogMapper emailLogMapper, ApplicationEventPublisher eventPublisher) {
        this.emailLogMapper = emailLogMapper;
        this.eventPublisher = eventPublisher;
    }

    public void enqueuePaymentSuccess(Order order, List<OrderItem> items, User user) {
        if (user == null || !StringUtils.hasText(user.getEmail())) {
            return;
        }
        String eventKey = "PAYMENT_CONFIRMED:" + order.getOrderNo();
        String subject = "订单支付成功通知 - 星槎商城";
        enqueue(eventKey, order, items, user, subject, buildPaymentContent(order, items));
    }

    public void enqueueShipment(Order order, List<OrderItem> items, User user) {
        if (user == null || !StringUtils.hasText(user.getEmail())) {
            return;
        }
        String eventKey = "SHIPMENT_CONFIRMED:" + order.getOrderNo();
        String subject = "订单发货通知 - 星槎商城";
        enqueue(eventKey, order, items, user, subject, buildShipmentContent(order, items));
    }

    private void enqueue(String eventKey, Order order, List<OrderItem> items, User user,
                         String subject, String content) {
        EmailLog log = new EmailLog();
        log.setEventKey(eventKey);
        log.setOrderNo(order.getOrderNo());
        log.setUserId(user.getId());
        log.setToEmail(user.getEmail());
        log.setSubject(subject);
        log.setContent(content);
        emailLogMapper.insertIgnore(log);
        if (log.getId() != null && log.getId() > 0) {
            eventPublisher.publishEvent(new EmailCreatedEvent(log.getId()));
        }
    }

    private String buildPaymentContent(Order order, List<OrderItem> items) {
        StringBuilder builder = new StringBuilder();
        builder.append("您好：\n\n")
                .append("您的订单已支付成功。\n")
                .append("订单号：").append(order.getOrderNo()).append("\n")
                .append("支付金额：¥").append(order.getTotalAmount().toPlainString()).append("\n")
                .append("支付方式：星槎钱包\n")
                .append("收货人：").append(order.getRecipientName())
                .append(" ").append(order.getRecipientPhone()).append("\n")
                .append("收货地址：").append(order.getShippingAddress()).append("\n\n")
                .append("商品明细：\n");
        appendItems(builder, items);
        builder.append("\n感谢您的购买。\n\n星槎商城");
        return builder.toString();
    }

    private String buildShipmentContent(Order order, List<OrderItem> items) {
        StringBuilder builder = new StringBuilder();
        builder.append("您好：\n\n")
                .append("您的订单已发出。\n")
                .append("订单号：").append(order.getOrderNo()).append("\n")
                .append("物流公司：").append(order.getShippingCompany()).append("\n")
                .append("物流单号：").append(order.getTrackingNo()).append("\n")
                .append("收货人：").append(order.getRecipientName())
                .append(" ").append(order.getRecipientPhone()).append("\n")
                .append("收货地址：").append(order.getShippingAddress()).append("\n\n")
                .append("商品明细：\n");
        appendItems(builder, items);
        builder.append("\n感谢您的购买。\n\n星槎商城");
        return builder.toString();
    }

    private void appendItems(StringBuilder builder, List<OrderItem> items) {
        for (OrderItem item : items) {
            builder.append("- ").append(item.getProductName())
                    .append(" x ").append(item.getQuantity())
                    .append("  ¥").append(item.getSubtotal().toPlainString())
                    .append("\n");
        }
    }
}
