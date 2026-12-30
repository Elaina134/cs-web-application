package com.xingcha.mall.admin.vo;

import java.math.BigDecimal;

/**
 * 后台商品详情。
 */
public record AdminProductView(
        Long id,
        String name,
        String subtitle,
        Long topCategoryId,
        String topCategoryName,
        Long categoryId,
        String subCategoryName,
        BigDecimal price,
        Integer stock,
        String coverImage,
        String description,
        String status,
        String createdAt,
        String updatedAt
) {
}
