package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon_template")
public class CouponTemplate extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String templateNo;
    private String couponName;
    private Integer couponType;
    private BigDecimal discountValue;
    private BigDecimal thresholdAmount;
    private BigDecimal maxDiscount;
    private Integer totalCount;
    private Integer receivedCount;
    private Integer usedCount;
    private Integer perLimit;
    private Integer validDays;
    private LocalDateTime validStartTime;
    private LocalDateTime validEndTime;
    private String useScope;
    private String scopeValue;
    private String description;
    private Integer status;
}
