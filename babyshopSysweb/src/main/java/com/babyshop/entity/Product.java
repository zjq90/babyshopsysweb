package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product")
public class Product extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String productNo;
    private String productName;
    private String barCode;
    private Long categoryId;
    private String brand;
    private String spec;
    private String unit;
    private BigDecimal costPrice;
    private BigDecimal salePrice;
    private BigDecimal vipPrice;
    private Integer stock;
    private Integer minStock;
    private Integer maxStock;
    private String image;
    private String description;
    private String suitableAge;
    private Integer pointsExchange;
    private Integer isHot;
    private Integer isNew;
    private Integer isRecommend;
    private Integer sort;
    private Integer status;

    @TableField(exist = false)
    private String categoryName;
}
