package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.Result;
import com.babyshop.entity.HardwareConfig;
import com.babyshop.mapper.HardwareConfigMapper;
import com.babyshop.service.HardwareConfigService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HardwareConfigServiceImpl extends ServiceImpl<HardwareConfigMapper, HardwareConfig> implements HardwareConfigService {

    @Override
    public List<HardwareConfig> getAllConfigs() {
        LambdaQueryWrapper<HardwareConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(HardwareConfig::getId);
        return this.list(wrapper);
    }

    @Override
    public HardwareConfig getByType(String hardwareType) {
        LambdaQueryWrapper<HardwareConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HardwareConfig::getHardwareType, hardwareType);
        return this.getOne(wrapper);
    }

    @Override
    public Result<HardwareConfig> addConfig(HardwareConfig config) {
        if (StrUtil.isBlank(config.getHardwareType())) {
            return Result.error("硬件类型不能为空");
        }
        if (StrUtil.isBlank(config.getHardwareName())) {
            return Result.error("硬件名称不能为空");
        }
        
        HardwareConfig exist = getByType(config.getHardwareType());
        if (exist != null) {
            return Result.error("硬件类型已存在");
        }
        
        this.save(config);
        return Result.success("添加成功", config);
    }

    @Override
    public Result<HardwareConfig> updateConfig(HardwareConfig config) {
        if (config.getId() == null) {
            HardwareConfig exist = getByType(config.getHardwareType());
            if (exist != null) {
                exist.setHardwareName(config.getHardwareName());
                exist.setConfigValue(config.getConfigValue());
                exist.setDescription(config.getDescription());
                exist.setStatus(config.getStatus());
                this.updateById(exist);
                return Result.success("更新成功", exist);
            }
            return addConfig(config);
        }
        
        HardwareConfig exist = this.getById(config.getId());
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
