package com.xingcha.mall.review.vo;

/**
 * 商品评价视图。
 */
public record ReviewView(
        Long id,
        Integer rating,
        String content,
        String reviewerName,
        String createdAt
) {
}
