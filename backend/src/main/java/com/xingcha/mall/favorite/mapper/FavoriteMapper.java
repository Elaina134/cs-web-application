package com.xingcha.mall.favorite.mapper;

import com.xingcha.mall.product.vo.ProductSummary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品收藏数据访问。
 */
@Mapper
public interface FavoriteMapper {

    List<ProductSummary> findProductsByUserId(@Param("userId") Long userId);

    long countByUserAndProduct(@Param("userId") Long userId,
                               @Param("productId") Long productId);

    int insert(@Param("userId") Long userId,
               @Param("productId") Long productId);

    int delete(@Param("userId") Long userId,
               @Param("productId") Long productId);
}
