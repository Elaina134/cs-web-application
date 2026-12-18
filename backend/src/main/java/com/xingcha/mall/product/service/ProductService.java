package com.xingcha.mall.product.service;

import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.product.dto.ProductQuery;
import com.xingcha.mall.product.mapper.ProductMapper;
import com.xingcha.mall.product.vo.ProductDetail;
import com.xingcha.mall.product.vo.ProductSummary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * 商品查询服务（当前只实现前台展示所需的公开查询）。
 */
@Service
public class ProductService {

    private static final Set<String> ALLOWED_SORTS = Set.of("newest", "price_asc", "price_desc");
    private static final int MAX_PAGE_SIZE = 50;

    private final ProductMapper productMapper;

    public ProductService(ProductMapper productMapper) {
        this.productMapper = productMapper;
    }

    public PageResult<ProductSummary> list(ProductQuery query) {
        normalize(query);
        long total = productMapper.count(query);
        if (total == 0) {
            return new PageResult<>(List.of(), 0, query.getPage(), query.getSize());
        }
        List<ProductSummary> list = productMapper.selectPage(query);
        return new PageResult<>(list, total, query.getPage(), query.getSize());
    }

    public ProductDetail detail(Long id) {
        if (id == null) {
            throw new BusinessException(400, "商品ID不能为空");
        }
        ProductDetail detail = productMapper.selectDetail(id);
        if (detail == null) {
            throw new BusinessException(404, "商品不存在或已下架");
        }
        return detail;
    }

    private void normalize(ProductQuery query) {
        int page = query.getPage() == null || query.getPage() < 1 ? 1 : query.getPage();
        int size = query.getSize() == null ? 12 : query.getSize();
        size = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);

        String sort = query.getSort();
        if (sort == null || !ALLOWED_SORTS.contains(sort)) {
            sort = "newest";
        }

        if (query.getCategoryId() != null && query.getCategoryId() <= 0) {
            query.setCategoryId(null);
        }
        if (query.getKeyword() != null) {
            String keyword = query.getKeyword().trim();
            query.setKeyword(keyword.isEmpty() ? null : keyword);
        }

        BigDecimal minPrice = query.getMinPrice();
        BigDecimal maxPrice = query.getMaxPrice();
        if (minPrice != null && minPrice.signum() < 0) {
            throw new BusinessException(400, "最低价格不能小于 0");
        }
        if (maxPrice != null && maxPrice.signum() < 0) {
            throw new BusinessException(400, "最高价格不能小于 0");
        }
        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BusinessException(400, "最低价格不能高于最高价格");
        }

        query.setPage(page);
        query.setSize(size);
        query.setSort(sort);
        query.setOffset((page - 1) * size);
    }
}
