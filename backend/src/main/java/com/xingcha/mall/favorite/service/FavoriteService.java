package com.xingcha.mall.favorite.service;

import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.favorite.mapper.FavoriteMapper;
import com.xingcha.mall.product.mapper.ProductMapper;
import com.xingcha.mall.product.vo.ProductSummary;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品收藏服务。
 */
@Service
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public FavoriteService(FavoriteMapper favoriteMapper, ProductMapper productMapper,
                           UserMapper userMapper) {
        this.favoriteMapper = favoriteMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    public List<ProductSummary> list(Long userId) {
        ensureCustomer(userId);
        return favoriteMapper.findProductsByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean add(Long userId, Long productId) {
        ensureCustomer(userId);
        if (productId == null || productMapper.selectDetail(productId) == null) {
            throw new BusinessException(404, "商品不存在或已下架");
        }
        if (favoriteMapper.countByUserAndProduct(userId, productId) == 0) {
            try {
                favoriteMapper.insert(userId, productId);
            } catch (DuplicateKeyException ignored) {
                // 并发重复收藏时，保留已有的收藏记录。
            }
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean remove(Long userId, Long productId) {
        ensureCustomer(userId);
        favoriteMapper.delete(userId, productId);
        return false;
    }

    private void ensureCustomer(Long userId) {
        User user = userMapper.findById(userId);
        if (user == null || !"CUSTOMER".equals(user.getRole())) {
            throw new BusinessException(403, "仅顾客可以使用收藏功能");
        }
    }
}
