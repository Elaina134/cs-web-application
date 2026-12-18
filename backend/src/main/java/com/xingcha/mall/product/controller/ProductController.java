package com.xingcha.mall.product.controller;

import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.product.dto.ProductQuery;
import com.xingcha.mall.product.service.ProductService;
import com.xingcha.mall.product.vo.ProductDetail;
import com.xingcha.mall.product.vo.ProductSummary;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

/**
 * 公开商品展示接口。
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ApiResponse<PageResult<ProductSummary>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        ProductQuery query = new ProductQuery();
        query.setKeyword(keyword);
        query.setCategoryId(categoryId);
        query.setMinPrice(minPrice);
        query.setMaxPrice(maxPrice);
        query.setSort(sort);
        query.setPage(page);
        query.setSize(size);
        return ApiResponse.ok(productService.list(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductDetail> detail(@PathVariable Long id) {
        return ApiResponse.ok(productService.detail(id));
    }
}
