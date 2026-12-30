package com.xingcha.mall.product.constant;

import java.util.Set;

/**
 * 商品状态。
 */
public final class ProductStatus {

    public static final String ON_SALE = "ON_SALE";
    public static final String OFF_SHELF = "OFF_SHELF";
    public static final String DELETED = "DELETED";

    public static final Set<String> EDITABLE = Set.of(ON_SALE, OFF_SHELF);

    private ProductStatus() {
    }
}
