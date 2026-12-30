package com.xingcha.mall.admin.service;

import com.xingcha.mall.admin.dto.AdminProductQuery;
import com.xingcha.mall.admin.dto.ProductSaveRequest;
import com.xingcha.mall.admin.mapper.AdminProductMapper;
import com.xingcha.mall.admin.vo.AdminProductSummary;
import com.xingcha.mall.admin.vo.AdminProductView;
import com.xingcha.mall.category.entity.Category;
import com.xingcha.mall.category.mapper.CategoryMapper;
import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.product.constant.ProductStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * 后台商品目录管理。
 */
@Service
public class AdminProductService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final String[] IMAGE_PREFIXES = {"/uploads/", "/seed/products/"};

    private final AdminProductMapper adminProductMapper;
    private final CategoryMapper categoryMapper;

    public AdminProductService(AdminProductMapper adminProductMapper, CategoryMapper categoryMapper) {
        this.adminProductMapper = adminProductMapper;
        this.categoryMapper = categoryMapper;
    }

    public PageResult<AdminProductSummary> list(AdminProductQuery query) {
        normalizeQuery(query);
        long total = adminProductMapper.count(query);
        if (total == 0) {
            return new PageResult<>(List.of(), 0, query.getPage(), query.getSize());
        }
        List<AdminProductSummary> list = adminProductMapper.selectPage(query);
        return new PageResult<>(list, total, query.getPage(), query.getSize());
    }

    public AdminProductView detail(Long id) {
        if (id == null) {
            throw new BusinessException(400, "商品 ID 不能为空");
        }
        AdminProductView view = adminProductMapper.findById(id);
        if (view == null) {
            throw new BusinessException(404, "商品不存在");
        }
        return view;
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminProductView create(ProductSaveRequest request) {
        normalizeProduct(request, ProductStatus.ON_SALE);
        adminProductMapper.insert(request);
        return detail(request.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminProductView update(Long id, ProductSaveRequest request) {
        AdminProductView existing = detail(id);
        if (ProductStatus.DELETED.equals(existing.status())) {
            throw new BusinessException(400, "已删除商品不能修改");
        }
        normalizeProduct(request, existing.status());
        int updated = adminProductMapper.update(id, request);
        if (updated == 0) {
            throw new BusinessException(409, "商品状态已变化，请刷新后重试");
        }
        return detail(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminProductView updateStatus(Long id, String status) {
        if (!ProductStatus.EDITABLE.contains(status)) {
            throw new BusinessException(400, "商品状态无效");
        }
        AdminProductView existing = detail(id);
        if (ProductStatus.DELETED.equals(existing.status())) {
            throw new BusinessException(400, "已删除商品不能上下架");
        }
        int updated = adminProductMapper.updateStatus(id, status);
        if (updated == 0) {
            throw new BusinessException(409, "商品状态已变化，请刷新后重试");
        }
        return detail(id);
    }

    @Transactional(rollbackFor = Exception.class)
    public AdminProductView delete(Long id) {
        AdminProductView existing = detail(id);
        if (ProductStatus.DELETED.equals(existing.status())) {
            return existing;
        }
        adminProductMapper.markDeleted(id);
        return detail(id);
    }

    private void normalizeQuery(AdminProductQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null ? 10 : query.getSize();
        size = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        String keyword = query.getKeyword();
        query.setKeyword(StringUtils.hasText(keyword) ? keyword.trim() : null);

        String status = query.getStatus();
        if (StringUtils.hasText(status)) {
            status = status.trim().toUpperCase();
            if (!ProductStatus.EDITABLE.contains(status) && !ProductStatus.DELETED.equals(status)) {
                throw new BusinessException(400, "商品状态无效");
            }
            query.setStatus(status);
        } else {
            query.setStatus(null);
        }

        if (query.getTopCategoryId() != null && query.getTopCategoryId() <= 0) {
            query.setTopCategoryId(null);
        }
        if (query.getCategoryId() != null && query.getCategoryId() <= 0) {
            query.setCategoryId(null);
        }
        query.setPage(page);
        query.setSize(size);
        query.setOffset((page - 1) * size);
    }

    private void normalizeProduct(ProductSaveRequest request, String fallbackStatus) {
        request.setName(request.getName().trim());
        request.setSubtitle(trimToNull(request.getSubtitle()));
        request.setCoverImage(trimToNull(request.getCoverImage()));
        request.setDescription(trimToNull(request.getDescription()));

        if (!StringUtils.hasText(request.getCoverImage())) {
            throw new BusinessException(400, "请上传商品封面图");
        }
        boolean localImage = false;
        for (String prefix : IMAGE_PREFIXES) {
            if (request.getCoverImage().startsWith(prefix)) {
                localImage = true;
                break;
            }
        }
        if (!localImage || request.getCoverImage().contains("..")) {
            throw new BusinessException(400, "商品封面图地址无效");
        }

        BigDecimal price = request.getPrice();
        if (price == null || price.signum() <= 0) {
            throw new BusinessException(400, "商品价格必须大于 0");
        }
        if (request.getStock() == null || request.getStock() < 0) {
            throw new BusinessException(400, "商品库存不能小于 0");
        }

        Category category = categoryMapper.findById(request.getCategoryId());
        if (category == null || !Integer.valueOf(2).equals(category.getLevel())
                || !Integer.valueOf(1).equals(category.getStatus())) {
            throw new BusinessException(400, "请选择有效的二级分类");
        }

        String status = StringUtils.hasText(request.getStatus())
                ? request.getStatus().trim().toUpperCase()
                : fallbackStatus;
        if (!ProductStatus.EDITABLE.contains(status)) {
            throw new BusinessException(400, "商品状态无效");
        }
        request.setStatus(status);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
