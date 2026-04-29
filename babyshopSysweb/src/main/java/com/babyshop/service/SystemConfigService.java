package com.babyshop.service;

import com.babyshop.entity.SystemConfig;

import java.util.List;
import java.util.Optional;

public interface SystemConfigService {
    
    Optional<SystemConfig> findById(Long id);
    
    Optional<SystemConfig> findByConfigKey(String configKey);
    
    List<SystemConfig> findAll();
    
    List<SystemConfig> findByConfigCategory(String category);
    
    List<SystemConfig> findByConfigCategoryAndStatus(String category, Integer status);
    
    SystemConfig save(SystemConfig config);
    
    void deleteById(Long id);
    
    boolean existsByConfigKey(String configKey);
    
    String getConfigValue(String configKey, String defaultValue);
    
    boolean getConfigValueAsBoolean(String configKey, boolean defaultValue);
    
    int getConfigValueAsInt(String configKey, int defaultValue);
    
    SystemConfig updateConfigValue(Long id, String value);
}
