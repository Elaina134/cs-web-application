package com.xingcha.mall.admin.controller;

import com.xingcha.mall.admin.dto.AdminProductQuery;
import com.xingcha.mall.admin.dto.ProductSaveRequest;
import com.xingcha.mall.admin.dto.ProductStatusRequest;
import com.xingcha.mall.admin.service.AdminProductService;
import com.xingcha.mall.admin.vo.AdminProductSummary;
import com.xingcha.mall.admin.vo.AdminProductView;
import com.xingcha.mall.common.api.ApiResponse;
import com.xingcha.mall.common.api.PageResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端商品目录接口。
 */
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final AdminProductService adminProductService;

    public AdminProductController(AdminProductService adminProductService) {
        this.adminProductService = adminProductService;
    }

    @GetMapping
    public ApiResponse<PageResult<AdminProductSummary>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long topCategoryId,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        AdminProductQuery query = new AdminProductQuery();
        query.setKeyword(keyword);
        query.setTopCategoryId(topCategoryId);
        query.setCategoryId(categoryId);
        query.setStatus(status);
        query.setPage(page);
        query.setSize(size);
        return ApiResponse.ok(adminProductService.list(query));
    }

    @GetMapping("/{id}")
    public ApiResponse<AdminProductView> detail(@PathVariable Long id) {
        return ApiResponse.ok(adminProductService.detail(id));
    }

    @PostMapping
    public ApiResponse<AdminProductView> create(@Valid @RequestBody ProductSaveRequest request) {
        return ApiResponse.ok(adminProductService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<AdminProductView> update(@PathVariable Long id,
                                                @Valid @RequestBody ProductSaveRequest request) {
        return ApiResponse.ok(adminProductService.update(id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<AdminProductView> delete(@PathVariable Long id) {
        return ApiResponse.ok(adminProductService.delete(id));
    }

    @PatchMapping("/{id}/status")
    public ApiResponse<AdminProductView> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody ProductStatusRequest request) {
        return ApiResponse.ok(adminProductService.updateStatus(id, request.status()));
    }
}
