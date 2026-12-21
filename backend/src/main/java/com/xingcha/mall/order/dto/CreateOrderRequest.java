package com.xingcha.mall.order.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 提交订单请求。
 */
public record CreateOrderRequest(
        @NotBlank(message = "收货人不能为空")
        @Size(max = 64, message = "收货人姓名过长")
        String recipientName,

        @NotBlank(message = "联系电话不能为空")
        @Pattern(regexp = "^[0-9+\\-\\s]{6,20}$", message = "联系电话格式不正确")
        String recipientPhone,

        @NotBlank(message = "收货地址不能为空")
        @Size(min = 5, max = 255, message = "收货地址长度不正确")
        String shippingAddress,

        @NotBlank(message = "请求编号不能为空")
        @Size(max = 64, message = "请求编号过长")
        String requestId
) {
}
