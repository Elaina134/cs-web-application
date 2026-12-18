package com.xingcha.mall.category.mapper;

import com.xingcha.mall.category.entity.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 分类查询。
 */
@Mapper
public interface CategoryMapper {

    List<Category> findEnabled();

    Category findById(Long id);
}
