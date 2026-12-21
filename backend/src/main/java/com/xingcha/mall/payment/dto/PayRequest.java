package com.xingcha.mall.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 钱包支付请求。
 */
public record PayRequest(
        @NotBlank(message = "支付密码不能为空")
        @Pattern(regexp = "\\d{6}", message = "支付密码必须是 6 位数字")
        String payPassword
) {
}
