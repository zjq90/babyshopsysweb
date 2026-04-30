package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("payment_method")
public class PaymentMethod extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String methodCode;
    private String methodName;
    private String methodType;
    private String configParams;
    private String description;
    private Integer sort;
    private Integer status;
}
