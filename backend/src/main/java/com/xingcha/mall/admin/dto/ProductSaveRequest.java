package com.xingcha.mall.admin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 后台新增或修改商品请求。
 */
public class ProductSaveRequest {

    private Long id;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 128, message = "商品名称不能超过 128 个字符")
    private String name;

    @Size(max = 255, message = "商品副标题不能超过 255 个字符")
    private String subtitle;

    @NotNull(message = "请选择二级分类")
    private Long categoryId;

    @NotNull(message = "请输入商品价格")
    @DecimalMin(value = "0.01", message = "商品价格必须大于 0")
    @Digits(integer = 10, fraction = 2, message = "商品价格最多保留两位小数")
    private BigDecimal price;

    @NotNull(message = "请输入商品库存")
    @Min(value = 0, message = "商品库存不能小于 0")
    private Integer stock;

    @Size(max = 255, message = "封面图片地址过长")
    private String coverImage;

    @Size(max = 5000, message = "商品描述不能超过 5000 个字符")
    private String description;

    @Pattern(regexp = "ON_SALE|OFF_SHELF", message = "商品状态无效")
    private String status;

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

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
