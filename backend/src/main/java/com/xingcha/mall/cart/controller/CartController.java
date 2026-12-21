package com.xingcha.mall.cart.controller;

import com.xingcha.mall.cart.dto.AddCartRequest;
import com.xingcha.mall.cart.dto.UpdateCartRequest;
import com.xingcha.mall.cart.service.CartService;
import com.xingcha.mall.cart.vo.CartView;
import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.security.SessionUser;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 购物车接口。
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<CartView> getCart(HttpServletRequest request) {
        return ApiResponse.ok(cartService.getCart(SessionUser.requireUserId(request)));
    }

    @PostMapping("/items")
    public ApiResponse<CartView> add(@Valid @RequestBody AddCartRequest body,
                                      HttpServletRequest request) {
        return ApiResponse.ok(cartService.add(SessionUser.requireUserId(request), body));
    }

    @PutMapping("/items/{itemId}")
    public ApiResponse<CartView> update(@PathVariable Long itemId,
                                        @Valid @RequestBody UpdateCartRequest body,
                                        HttpServletRequest request) {
        return ApiResponse.ok(cartService.updateQuantity(SessionUser.requireUserId(request), itemId, body));
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<CartView> remove(@PathVariable Long itemId,
                                        HttpServletRequest request) {
        return ApiResponse.ok(cartService.remove(SessionUser.requireUserId(request), itemId));
    }
}
