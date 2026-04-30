package com.babyshop.service;

import com.babyshop.common.Result;
import com.babyshop.entity.HardwareConfig;

import java.util.List;

public interface HardwareConfigService {
    
    List<HardwareConfig> getAllConfigs();
    
    HardwareConfig getByType(String hardwareType);
    
    Result<HardwareConfig> addConfig(HardwareConfig config);
    
    Result<HardwareConfig> updateConfig(HardwareConfig config);
    
    Result<?> deleteConfig(Long id);
}
