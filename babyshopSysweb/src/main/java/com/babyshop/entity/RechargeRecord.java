package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("recharge_record")
public class RechargeRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String rechargeNo;
    private Long memberId;
    private BigDecimal rechargeAmount;
    private BigDecimal bonusAmount;
    private Integer bonusPoints;
    private BigDecimal totalAmount;
    private String paymentMethod;
    private String operator;
    private String remark;
    private Integer status;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String memberPhone;
}
