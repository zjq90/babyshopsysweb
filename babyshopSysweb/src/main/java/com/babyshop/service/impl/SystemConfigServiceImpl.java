package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.Result;
import com.babyshop.entity.SystemConfig;
import com.babyshop.mapper.SystemConfigMapper;
import com.babyshop.service.SystemConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SystemConfigServiceImpl extends ServiceImpl<SystemConfigMapper, SystemConfig> implements SystemConfigService {

    @Override
    public List<SystemConfig> getAllConfigs() {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(SystemConfig::getId);
        return this.list(wrapper);
    }

    @Override
    public SystemConfig getByKey(String configKey) {
        LambdaQueryWrapper<SystemConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemConfig::getConfigKey, configKey);
        return this.getOne(wrapper);
    }

    @Override
    public String getValueByKey(String configKey, String defaultValue) {
        SystemConfig config = getByKey(configKey);
        return config != null && StrUtil.isNotBlank(config.getConfigValue()) ? config.getConfigValue() : defaultValue;
    }

    @Override
    public Result<SystemConfig> addConfig(SystemConfig config) {
        if (StrUtil.isBlank(config.getConfigKey())) {
            return Result.error("配置键不能为空");
        }
        if (StrUtil.isBlank(config.getConfigName())) {
            return Result.error("配置名称不能为空");
        }
        
        SystemConfig exist = getByKey(config.getConfigKey());
        if (exist != null) {
            return Result.error("配置键已存在");
        }
        
        this.save(config);
        return Result.success("添加成功", config);
    }

    @Override
    public Result<SystemConfig> updateConfig(SystemConfig config) {
        if (config.getId() == null) {
            SystemConfig exist = getByKey(config.getConfigKey());
            if (exist != null) {
                exist.setConfigValue(config.getConfigValue());
                exist.setDescription(config.getDescription());
                this.updateById(exist);
                return Result.success("更新成功", exist);
            }
            return addConfig(config);
        }
        
        SystemConfig exist = this.getById(config.getId());
        if (exist == null) {
            return Result.error("配置不存在");
        }
        this.updateById(config);
        return Result.success("更新成功", config);
    }

    @Override
    public Result<?> deleteConfig(Long id) {
        this.removeById(id);
        return Result.success("删除成功");
    }
}
