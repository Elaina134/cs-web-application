package com.xingcha.mall.payment.service;

import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.mail.service.MailService;
import com.xingcha.mall.order.constant.OrderStatus;
import com.xingcha.mall.order.entity.Order;
import com.xingcha.mall.order.entity.OrderItem;
import com.xingcha.mall.order.mapper.OrderMapper;
import com.xingcha.mall.payment.dto.PayRequest;
import com.xingcha.mall.payment.entity.PaymentRecord;
import com.xingcha.mall.payment.mapper.PaymentRecordMapper;
import com.xingcha.mall.payment.vo.PaymentView;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import com.xingcha.mall.wallet.entity.Wallet;
import com.xingcha.mall.wallet.entity.WalletLedger;
import com.xingcha.mall.wallet.mapper.WalletLedgerMapper;
import com.xingcha.mall.wallet.mapper.WalletMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 星槎钱包支付。
 */
@Service
public class PaymentService {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final OrderMapper orderMapper;
    private final WalletMapper walletMapper;
    private final WalletLedgerMapper walletLedgerMapper;
    private final PaymentRecordMapper paymentRecordMapper;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final MailService mailService;

    public PaymentService(OrderMapper orderMapper, WalletMapper walletMapper,
                          WalletLedgerMapper walletLedgerMapper,
                          PaymentRecordMapper paymentRecordMapper, UserMapper userMapper,
                          PasswordEncoder passwordEncoder, MailService mailService) {
        this.orderMapper = orderMapper;
        this.walletMapper = walletMapper;
        this.walletLedgerMapper = walletLedgerMapper;
        this.paymentRecordMapper = paymentRecordMapper;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.mailService = mailService;
    }

    @Transactional(rollbackFor = Exception.class)
    public PaymentView pay(Long userId, String orderNo, PayRequest request) {
        Order order = orderMapper.findByOrderNoAndUserIdForUpdate(orderNo, userId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        if (!OrderStatus.PENDING_PAYMENT.equals(order.getStatus())) {
            if (OrderStatus.CANCELLED.equals(order.getStatus())) {
                throw new BusinessException(400, "订单已取消");
            }
            throw new BusinessException(409, "订单已支付");
        }

        Wallet wallet = walletMapper.findByUserIdForUpdate(userId);
        if (wallet == null) {
            throw new BusinessException(404, "钱包不存在");
        }
        if (wallet.getPayPasswordHash() == null || wallet.getPayPasswordHash().isBlank()) {
            throw new BusinessException(400, "请先设置支付密码");
        }
        if (!passwordEncoder.matches(request.payPassword(), wallet.getPayPasswordHash())) {
            throw new BusinessException(400, "支付密码错误");
        }

        BigDecimal amount = order.getTotalAmount();
        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new BusinessException(400, "钱包余额不足");
        }
        if (walletMapper.deductBalance(userId, amount) == 0) {
            throw new BusinessException(400, "钱包余额不足");
        }

        LocalDateTime paidAt = LocalDateTime.now();
        String paymentNo = generatePaymentNo();
        PaymentRecord record = new PaymentRecord();
        record.setPaymentNo(paymentNo);
        record.setOrderNo(orderNo);
        record.setUserId(userId);
        record.setAmount(amount);
        record.setMethod("XINGCHA_WALLET");
        record.setPaidAt(paidAt);
        paymentRecordMapper.insert(record);

        BigDecimal balanceAfter = wallet.getBalance().subtract(amount);
        WalletLedger ledger = new WalletLedger();
        ledger.setUserId(userId);
        ledger.setType("PAYMENT");
        ledger.setAmount(amount.negate());
        ledger.setBalanceAfter(balanceAfter);
        ledger.setBizNo("PAY-" + paymentNo);
        ledger.setOrderNo(orderNo);
        ledger.setRemark("订单支付");
        walletLedgerMapper.insert(ledger);

        int updated = orderMapper.markPaid(orderNo, paymentNo, paidAt);
        if (updated == 0) {
            throw new BusinessException(409, "订单状态已变化，请刷新后重试");
        }

        order.setStatus(OrderStatus.PAID);
        order.setPaymentNo(paymentNo);
        order.setPaidAt(paidAt);
        List<OrderItem> items = orderMapper.findItemsByOrderId(order.getId());
        User user = userMapper.findById(userId);
        mailService.enqueuePaymentSuccess(order, items, user);

        return PaymentView.of(paymentNo, orderNo, amount, balanceAfter, paidAt);
    }

    private String generatePaymentNo() {
        String date = LocalDate.now().format(DATE_FORMAT);
        String random = UUID.randomUUID().toString().replace("-", "").substring(0, 24);
        return "PAY" + date + random;
    }
}
