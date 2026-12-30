package com.xingcha.mall.review.service;

import com.xingcha.mall.common.api.PageResult;
import com.xingcha.mall.common.exception.BusinessException;
import com.xingcha.mall.product.mapper.ProductMapper;
import com.xingcha.mall.product.vo.ProductDetail;
import com.xingcha.mall.review.dto.CreateReviewRequest;
import com.xingcha.mall.review.entity.ProductReview;
import com.xingcha.mall.review.mapper.ProductReviewMapper;
import com.xingcha.mall.review.vo.ReviewView;
import com.xingcha.mall.user.entity.User;
import com.xingcha.mall.user.mapper.UserMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 商品评价服务。
 */
@Service
public class ReviewService {

    private static final int MAX_PAGE_SIZE = 20;

    private final ProductReviewMapper productReviewMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public ReviewService(ProductReviewMapper productReviewMapper, ProductMapper productMapper,
                         UserMapper userMapper) {
        this.productReviewMapper = productReviewMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    public PageResult<ReviewView> list(Long productId, int page, int size) {
        ensureProduct(productId);
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        long total = productReviewMapper.countByProductId(productId);
        if (total == 0) {
            return new PageResult<>(List.of(), 0, safePage, safeSize);
        }
        List<ReviewView> list = productReviewMapper.findPageByProductId(
                productId, (safePage - 1) * safeSize, safeSize);
        return new PageResult<>(list, total, safePage, safeSize);
    }

    @Transactional(rollbackFor = Exception.class)
    public ReviewView create(Long userId, CreateReviewRequest request) {
        User user = userMapper.findById(userId);
        if (user == null || !"CUSTOMER".equals(user.getRole())) {
            throw new BusinessException(403, "仅顾客可以评价商品");
        }
        ensureProduct(request.productId());
        if (productReviewMapper.countByUserAndProduct(userId, request.productId()) > 0) {
            throw new BusinessException(409, "你已经评价过该商品");
        }
        Long orderId = productReviewMapper.findCompletedOrderId(userId, request.productId());
        if (orderId == null) {
            throw new BusinessException(400, "完成订单后才可以评价该商品");
        }

        ProductReview review = new ProductReview();
        review.setProductId(request.productId());
        review.setUserId(userId);
        review.setOrderId(orderId);
        review.setRating(request.rating());
        review.setContent(request.content().trim());
        try {
            productReviewMapper.insert(review);
        } catch (DuplicateKeyException exception) {
            throw new BusinessException(409, "你已经评价过该商品");
        }
        return productReviewMapper.findViewById(review.getId());
    }

    private void ensureProduct(Long productId) {
        if (productId == null) {
            throw new BusinessException(400, "商品 ID 不能为空");
        }
        ProductDetail detail = productMapper.selectDetail(productId);
        if (detail == null) {
            throw new BusinessException(404, "商品不存在或已下架");
        }
    }
}
