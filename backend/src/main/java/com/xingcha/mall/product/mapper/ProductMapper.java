package com.xingcha.mall.product.mapper;

import com.xingcha.mall.product.dto.ProductQuery;
import com.xingcha.mall.product.vo.ProductDetail;
import com.xingcha.mall.product.vo.ProductSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品查询。
 */
@Mapper
public interface ProductMapper {

    List<ProductSummary> selectPage(ProductQuery query);

    long count(ProductQuery query);

    ProductDetail selectDetail(@Param("id") Long id);

    int decreaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    int increaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);
}
