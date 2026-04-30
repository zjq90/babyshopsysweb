package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("member_level")
public class MemberLevel extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String levelName;
    private String levelCode;
    private Integer minPoints;
    private BigDecimal discountRate;
    private String description;
    private Integer status;
}
