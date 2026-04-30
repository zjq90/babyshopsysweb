package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("hardware_config")
public class HardwareConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String hardwareType;
    private String hardwareName;
    private String configParams;
    private String port;
    private Integer baudRate;
    private Integer isDefault;
    private String description;
    private Integer status;
}
