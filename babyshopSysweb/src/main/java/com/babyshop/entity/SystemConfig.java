package com.babyshop.entity;

import com.babyshop.common.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("system_config")
public class SystemConfig extends BaseEntity {
    private static final long serialVersionUID = 1L;

    private String configKey;
    private String configValue;
    private String configName;
    private String configGroup;
    private String configType;
    private String optionValues;
    private String description;
    private Integer sort;
    private Integer status;
}
