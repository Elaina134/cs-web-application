package com.xingcha.mall.category.vo;

import com.xingcha.mall.category.entity.Category;

import java.util.ArrayList;
import java.util.List;

/**
 * 分类树节点。
 */
public class CategoryTreeView {

    private Long id;
    private String name;
    private Integer level;
    private List<CategoryTreeView> children = new ArrayList<>();

    public static CategoryTreeView from(Category category) {
        CategoryTreeView view = new CategoryTreeView();
        view.setId(category.getId());
        view.setName(category.getName());
        view.setLevel(category.getLevel());
        return view;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public List<CategoryTreeView> getChildren() {
        return children;
    }

    public void setChildren(List<CategoryTreeView> children) {
        this.children = children;
    }
}
