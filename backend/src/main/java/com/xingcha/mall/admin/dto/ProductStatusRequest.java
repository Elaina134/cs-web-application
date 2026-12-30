package com.xingcha.mall.admin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 商品上下架请求。
 */
public record ProductStatusRequest(
        @NotBlank(message = "商品状态不能为空")
        @Pattern(regexp = "ON_SALE|OFF_SHELF", message = "商品状态无效")
        String status
) {
}
