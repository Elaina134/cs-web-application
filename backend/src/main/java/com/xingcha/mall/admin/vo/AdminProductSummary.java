package com.xingcha.mall.admin.vo;

import java.math.BigDecimal;

/**
 * 后台商品列表项。
 */
public record AdminProductSummary(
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
        String status,
        String createdAt,
        String updatedAt
) {
}
