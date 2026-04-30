package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_info")
public class OrderInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String orderNo;
    private Long memberId;
    private String memberName;
    private String memberPhone;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal pointsDiscount;
    private BigDecimal couponDiscount;
    private BigDecimal payAmount;
    private String paymentMethod;
    private String paymentMethodName;
    private Integer usePoints;
    private Long useCouponId;
    private Integer givePoints;
    private Integer orderType;
    private Long sourceOrderId;
    private String operator;
    private String remark;
    private Integer status;
    private LocalDateTime payTime;
    private LocalDateTime finishTime;

    @TableField(exist = false)
    private List<OrderItem> orderItems;
}
