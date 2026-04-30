package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_item")
public class OrderItem extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long orderId;
    private String orderNo;
    private Long productId;
    private String productNo;
    private String productName;
    private String barCode;
    private String spec;
    private String unit;
    private Integer quantity;
    private BigDecimal salePrice;
    private BigDecimal costPrice;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer givePoints;
    private Integer status;
}
