package com.xingcha.mall.category.controller;

import com.xingcha.mall.category.service.CategoryService;
import com.xingcha.mall.category.vo.CategoryTreeView;
import com.xingcha.mall.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 公开分类接口。
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ApiResponse<List<CategoryTreeView>> list() {
        return ApiResponse.ok(categoryService.listTree());
    }
}
