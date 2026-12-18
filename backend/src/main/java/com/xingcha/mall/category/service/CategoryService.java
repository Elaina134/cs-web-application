package com.xingcha.mall.category.service;

import com.xingcha.mall.category.entity.Category;
import com.xingcha.mall.category.mapper.CategoryMapper;
import com.xingcha.mall.category.vo.CategoryTreeView;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 分类树查询。
 */
@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryService(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    public List<Category> listEnabled() {
        return categoryMapper.findEnabled();
    }

    /**
     * 返回一级分类及其二级子分类。商品挂载在二级分类上。
     */
    public List<CategoryTreeView> listTree() {
        List<Category> categories = categoryMapper.findEnabled();
        Map<Long, CategoryTreeView> roots = new LinkedHashMap<>();
        List<Category> secondLevel = new ArrayList<>();

        for (Category category : categories) {
            if (Integer.valueOf(1).equals(category.getLevel())) {
                roots.put(category.getId(), CategoryTreeView.from(category));
            } else if (Integer.valueOf(2).equals(category.getLevel())) {
                secondLevel.add(category);
            }
        }

        for (Category category : secondLevel) {
            CategoryTreeView parent = roots.get(category.getParentId());
            if (parent != null) {
                parent.getChildren().add(CategoryTreeView.from(category));
            }
        }

        return new ArrayList<>(roots.values());
    }
}
