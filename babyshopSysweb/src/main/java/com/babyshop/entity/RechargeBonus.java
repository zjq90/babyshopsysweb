package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recharge_bonus")
public class RechargeBonus extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private BigDecimal rechargeAmount;
    private BigDecimal bonusAmount;
    private Integer bonusPoints;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;
}
