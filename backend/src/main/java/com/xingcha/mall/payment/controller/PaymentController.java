package com.xingcha.mall.payment.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.security.SessionUser;
import com.xingcha.mall.payment.dto.PayRequest;
import com.xingcha.mall.payment.service.PaymentService;
import com.xingcha.mall.payment.vo.PaymentView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单支付接口。
 */
@RestController
@RequestMapping("/api/orders")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/{orderNo}/pay")
    public ApiResponse<PaymentView> pay(@PathVariable String orderNo,
                                        @Valid @RequestBody PayRequest body,
                                        HttpServletRequest request) {
        Long userId = SessionUser.requireUserId(request);
        return ApiResponse.ok(paymentService.pay(userId, orderNo, body));
    }
}
