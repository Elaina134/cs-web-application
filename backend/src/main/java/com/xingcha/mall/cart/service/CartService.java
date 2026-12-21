package com.xingcha.mall.cart.service;

import com.xingcha.mall.cart.dto.AddCartRequest;
import com.xingcha.mall.cart.dto.UpdateCartRequest;
import com.xingcha.mall.cart.entity.CartItem;
import com.xingcha.mall.cart.mapper.CartItemMapper;
import com.xingcha.mall.cart.vo.CartItemView;
import com.xingcha.mall.cart.vo.CartView;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.product.service.ProductService;
import com.xingcha.mall.product.vo.ProductDetail;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车服务。
 */
@Service
public class CartService {

    private final CartItemMapper cartItemMapper;
    private final ProductService productService;

    public CartService(CartItemMapper cartItemMapper, ProductService productService) {
        this.cartItemMapper = cartItemMapper;
        this.productService = productService;
    }

    public CartView getCart(Long userId) {
        List<CartItemView> items = cartItemMapper.findCartItems(userId);
        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItemView item : items) {
            if (item.quantity() != null) {
                totalQuantity += item.quantity();
            }
            if (item.subtotal() != null) {
                totalAmount = totalAmount.add(item.subtotal());
            }
        }
        return new CartView(items, totalQuantity, totalAmount);
    }

    @Transactional(rollbackFor = Exception.class)
    public CartView add(Long userId, AddCartRequest request) {
        ProductDetail product = productService.detail(request.productId());
        if (product.getStock() == null || product.getStock() <= 0) {
            throw new BusinessException(400, "商品已售罄");
        }
        if (request.quantity() > product.getStock()) {
            throw new BusinessException(400, "购买数量超过库存");
        }

        CartItem existing = cartItemMapper.findByUserAndProduct(userId, request.productId());
        if (existing != null) {
            int newQuantity = existing.getQuantity() + request.quantity();
            if (newQuantity > product.getStock()) {
                throw new BusinessException(400, "购物车商品数量超过库存");
            }
            cartItemMapper.updateQuantity(existing.getId(), userId, newQuantity);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(request.productId());
            item.setQuantity(request.quantity());
            cartItemMapper.insert(item);
        }
        return getCart(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public CartView updateQuantity(Long userId, Long itemId, UpdateCartRequest request) {
        CartItem item = cartItemMapper.findByIdAndUserId(itemId, userId);
        if (item == null) {
            throw new BusinessException(404, "购物车商品不存在");
        }

        ProductDetail product = productService.detail(item.getProductId());
        if (request.quantity() > product.getStock()) {
            throw new BusinessException(400, "购买数量超过库存");
        }
        cartItemMapper.updateQuantity(itemId, userId, request.quantity());
        return getCart(userId);
    }

    public CartView remove(Long userId, Long itemId) {
        cartItemMapper.deleteByIdAndUserId(itemId, userId);
        return getCart(userId);
    }
}
