package com.xingcha.mall.cart.mapper;

import com.xingcha.mall.cart.entity.CartItem;
import com.xingcha.mall.cart.vo.CartCheckoutItem;
import com.xingcha.mall.cart.vo.CartItemView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 购物车数据访问。
 */
@Mapper
public interface CartItemMapper {

    List<CartItemView> findCartItems(@Param("userId") Long userId);

    List<CartCheckoutItem> findCheckoutItems(@Param("userId") Long userId);

    CartItem findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    CartItem findByUserAndProduct(@Param("userId") Long userId, @Param("productId") Long productId);

    int insert(CartItem item);

    int updateQuantity(@Param("id") Long id,
                       @Param("userId") Long userId,
                       @Param("quantity") Integer quantity);

    int deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    int deleteByIds(@Param("userId") Long userId, @Param("ids") List<Long> ids);
}
