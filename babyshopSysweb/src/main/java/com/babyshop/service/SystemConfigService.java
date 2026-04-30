package com.babyshop.service;

import com.babyshop.common.Result;
import com.babyshop.entity.SystemConfig;

import java.util.List;

public interface SystemConfigService {
    
    List<SystemConfig> getAllConfigs();
    
    SystemConfig getByKey(String configKey);
    
    String getValueByKey(String configKey, String defaultValue);
    
    Result<SystemConfig> addConfig(SystemConfig config);
    
    Result<SystemConfig> updateConfig(SystemConfig config);
    
    Result<?> deleteConfig(Long id);
}
