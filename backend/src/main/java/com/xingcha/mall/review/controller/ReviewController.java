package com.xingcha.mall.review.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.security.SessionUser;
import com.xingcha.mall.review.dto.CreateReviewRequest;
import com.xingcha.mall.review.service.ReviewService;
import com.xingcha.mall.review.vo.ReviewView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商品评价接口。
 */
@RestController
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/api/products/{productId}/reviews")
    public ApiResponse<PageResult<ReviewView>> list(
            @PathVariable Long productId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok(reviewService.list(productId, page, size));
    }

    @PostMapping("/api/reviews")
    public ApiResponse<ReviewView> create(@Valid @RequestBody CreateReviewRequest request,
                                          HttpServletRequest httpRequest) {
        Long userId = SessionUser.requireUserId(httpRequest);
        return ApiResponse.ok(reviewService.create(userId, request));
    }
}
