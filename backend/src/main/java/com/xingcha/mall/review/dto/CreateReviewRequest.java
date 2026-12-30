package com.xingcha.mall.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * 新增商品评价请求。
 */
public record CreateReviewRequest(
        @NotNull(message = "商品 ID 不能为空")
        Long productId,
        @NotNull(message = "请选择评分")
        @Min(value = 1, message = "评分最低为 1 星")
        @Max(value = 5, message = "评分最高为 5 星")
        Integer rating,
        @NotBlank(message = "请输入评价内容")
        @Size(max = 500, message = "评价内容不能超过 500 个字符")
        String content
) {
}
