package com.xingcha.mall.favorite.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.security.SessionUser;
import com.xingcha.mall.favorite.dto.FavoriteRequest;
import com.xingcha.mall.favorite.service.FavoriteService;
import com.xingcha.mall.product.vo.ProductSummary;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品收藏接口。
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ApiResponse<List<ProductSummary>> list(HttpServletRequest request) {
        return ApiResponse.ok(favoriteService.list(SessionUser.requireUserId(request)));
    }

    @PostMapping
    public ApiResponse<Boolean> add(@Valid @RequestBody FavoriteRequest body,
                                    HttpServletRequest request) {
        return ApiResponse.ok(favoriteService.add(
                SessionUser.requireUserId(request), body.productId()));
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<Boolean> remove(@PathVariable Long productId,
                                       HttpServletRequest request) {
        return ApiResponse.ok(favoriteService.remove(
                SessionUser.requireUserId(request), productId));
    }
}
