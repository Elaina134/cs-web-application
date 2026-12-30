package com.xingcha.mall.admin.mapper;

import com.xingcha.mall.admin.dto.AdminProductQuery;
import com.xingcha.mall.admin.dto.ProductSaveRequest;
import com.xingcha.mall.admin.vo.AdminProductSummary;
import com.xingcha.mall.admin.vo.AdminProductView;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 后台商品数据访问。
 */
@Mapper
public interface AdminProductMapper {

    long count(AdminProductQuery query);

    List<AdminProductSummary> selectPage(AdminProductQuery query);

    AdminProductView findById(@Param("id") Long id);

    int insert(ProductSaveRequest product);

    int update(@Param("id") Long id, @Param("product") ProductSaveRequest product);

    int updateStatus(@Param("id") Long id, @Param("status") String status);

    int markDeleted(@Param("id") Long id);
}
