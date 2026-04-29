package com.babyshop.service.impl;

import com.babyshop.entity.SystemConfig;
import com.babyshop.repository.SystemConfigRepository;
import com.babyshop.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {
    
    @Autowired
    private SystemConfigRepository configRepository;
    
    @Override
    public Optional<SystemConfig> findById(Long id) {
        return configRepository.findById(id);
    }
    
    @Override
    public Optional<SystemConfig> findByConfigKey(String configKey) {
        return configRepository.findByConfigKey(configKey);
    }
    
    @Override
    public List<SystemConfig> findAll() {
        return configRepository.findAll();
    }
    
    @Override
    public List<SystemConfig> findByConfigCategory(String category) {
        return configRepository.findByConfigCategory(category);
    }
    
    @Override
    public List<SystemConfig> findByConfigCategoryAndStatus(String category, Integer status) {
        return configRepository.findByConfigCategoryAndStatus(category, status);
    }
    
    @Override
    public SystemConfig save(SystemConfig config) {
        return configRepository.save(config);
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        configRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByConfigKey(String configKey) {
        return configRepository.existsByConfigKey(configKey);
    }
    
    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        Optional<SystemConfig> configOpt = configRepository.findByConfigKey(configKey);
        return configOpt.map(SystemConfig::getConfigValue).orElse(defaultValue);
    }
    
    @Override
    public boolean getConfigValueAsBoolean(String configKey, boolean defaultValue) {
        Optional<SystemConfig> configOpt = configRepository.findByConfigKey(configKey);
        if (configOpt.isPresent()) {
            String value = configOpt.get().getConfigValue();
            return "true".equalsIgnoreCase(value) || "1".equals(value);
        }
        return defaultValue;
    }
    
    @Override
    public int getConfigValueAsInt(String configKey, int defaultValue) {
        Optional<SystemConfig> configOpt = configRepository.findByConfigKey(configKey);
        if (configOpt.isPresent()) {
            try {
                return Integer.parseInt(configOpt.get().getConfigValue());
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }
    
    @Override
    @Transactional
    public SystemConfig updateConfigValue(Long id, String value) {
        Optional<SystemConfig> configOpt = configRepository.findById(id);
        if (!configOpt.isPresent()) {
            throw new RuntimeException("配置不存在");
        }
        SystemConfig config = configOpt.get();
        config.setConfigValue(value);
        return configRepository.save(config);
    }
}
