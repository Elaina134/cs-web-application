package com.xingcha.mall.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 设置/修改支付密码。
 * 首次设置时 oldPayPassword 可为空；已设置后修改需要校验旧支付密码。
 */
public record PayPasswordRequest(
        String oldPayPassword,

        @NotBlank(message = "支付密码不能为空")
        @Pattern(regexp = "\\d{6}", message = "支付密码必须是 6 位数字")
        String newPayPassword,

        @NotBlank(message = "确认支付密码不能为空")
        String confirmPayPassword
) {
}
