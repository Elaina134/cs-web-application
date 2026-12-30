package com.xingcha.mall.review.mapper;

import com.xingcha.mall.review.entity.ProductReview;
import com.xingcha.mall.review.vo.ReviewView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品评价数据访问。
 */
@Mapper
public interface ProductReviewMapper {

    long countByProductId(@Param("productId") Long productId);

    List<ReviewView> findPageByProductId(@Param("productId") Long productId,
                                         @Param("offset") int offset,
                                         @Param("limit") int limit);

    ReviewView findViewById(@Param("id") Long id);

    long countByUserAndProduct(@Param("userId") Long userId,
                               @Param("productId") Long productId);

    Long findCompletedOrderId(@Param("userId") Long userId,
                              @Param("productId") Long productId);

    int insert(ProductReview review);
}
