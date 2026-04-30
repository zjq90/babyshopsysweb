package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member_coupon")
public class MemberCoupon extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String couponNo;
    private Long templateId;
    private Long memberId;
    private String couponName;
    private Integer couponType;
    private BigDecimal discountValue;
    private BigDecimal thresholdAmount;
    private LocalDateTime validStartTime;
    private LocalDateTime validEndTime;
    private Long orderId;
    private LocalDateTime useTime;
    private Integer status;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String memberPhone;
}
