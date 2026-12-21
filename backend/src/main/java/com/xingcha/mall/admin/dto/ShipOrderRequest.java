package com.xingcha.mall.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 发货请求。
 */
public record ShipOrderRequest(
        @NotBlank(message = "物流公司不能为空")
        @Size(max = 64, message = "物流公司名称过长")
        String shippingCompany,

        @NotBlank(message = "物流单号不能为空")
        @Size(max = 64, message = "物流单号过长")
        String trackingNo
) {
}
