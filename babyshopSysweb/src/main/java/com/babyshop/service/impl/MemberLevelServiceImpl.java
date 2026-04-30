package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.Result;
import com.babyshop.entity.MemberLevel;
import com.babyshop.mapper.MemberLevelMapper;
import com.babyshop.service.MemberLevelService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberLevelServiceImpl extends ServiceImpl<MemberLevelMapper, MemberLevel> implements MemberLevelService {

    @Override
    public List<MemberLevel> getAllLevels() {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1).orderByAsc(MemberLevel::getSort);
        return this.list(wrapper);
    }

    @Override
    public MemberLevel getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public MemberLevel getDefaultLevel() {
        LambdaQueryWrapper<MemberLevel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberLevel::getStatus, 1)
                .orderByAsc(MemberLevel::getSort)
                .last("LIMIT 1");
        return this.getOne(wrapper);
    }

    @Override
    public Result<MemberLevel> addLevel(MemberLevel level) {
        if (StrUtil.isBlank(level.getLevelName())) {
            return Result.error("等级名称不能为空");
        }
        if (level.getSort() == null) {
            level.setSort(0);
        }
        if (level.getStatus() == null) {
            level.setStatus(1);
        }
        
        this.save(level);
        return Result.success("添加成功", level);
    }

    @Override
    public Result<MemberLevel> updateLevel(MemberLevel level) {
        MemberLevel exist = this.getById(level.getId());
        if (exist == null) {
            return Result.error("会员等级不存在");
        }
        this.updateById(level);
        return Result.success("更新成功", level);
    }

    @Override
    public Result<?> deleteLevel(Long id) {
        this.removeById(id);
        return Result.success("删除成功");
    }
}
