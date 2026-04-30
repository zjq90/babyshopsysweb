package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member")
public class Member extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String memberNo;
    private String memberName;
    private String phone;
    private Integer gender;
    private LocalDate birthday;
    private String idCard;
    private String email;
    private String address;
    private Long levelId;
    private Integer totalPoints;
    private Integer availablePoints;
    private BigDecimal totalBalance;
    private BigDecimal totalRecharge;
    private BigDecimal totalConsume;
    private Integer consumeCount;
    private String source;
    private String remark;
    private Integer status;

    @TableField(exist = false)
    private String levelName;
    @TableField(exist = false)
    private BigDecimal discountRate;
}
