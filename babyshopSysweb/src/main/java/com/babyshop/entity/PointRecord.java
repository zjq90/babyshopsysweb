package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("point_record")
public class PointRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String recordNo;
    private Long memberId;
    private Integer type;
    private Integer points;
    private Integer balancePoints;
    private String sourceType;
    private Long sourceId;
    private String description;
    private LocalDateTime expireTime;
    private String operator;
    private String remark;
    private Integer status;

    @TableField(exist = false)
    private String memberName;
    @TableField(exist = false)
    private String memberPhone;
}
