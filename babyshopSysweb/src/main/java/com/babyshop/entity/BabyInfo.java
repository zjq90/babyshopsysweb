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
@TableName("baby_info")
public class BabyInfo extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private Long memberId;
    private String babyName;
    private Integer babyGender;
    private LocalDate babyBirthday;
    private LocalDate expectedBirthday;
    private Integer isBorn;
    private BigDecimal weight;
    private BigDecimal height;
    private String bloodType;
    private String allergyHistory;
    private String consumePreference;
    private String healthStatus;
    private String remark;
    private Integer status;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String memberPhone;
    @TableField(exist = false)
    private Integer ageMonths;
}
