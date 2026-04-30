package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.BabyInfo;
import com.babyshop.entity.Member;
import com.babyshop.mapper.BabyInfoMapper;
import com.babyshop.mapper.MemberMapper;
import com.babyshop.service.BabyInfoService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BabyInfoServiceImpl extends ServiceImpl<BabyInfoMapper, BabyInfo> implements BabyInfoService {

    private final MemberMapper memberMapper;

    @Override
    public PageResult<BabyInfo> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer status) {
        Page<BabyInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<BabyInfo> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(BabyInfo::getMemberId, memberId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(BabyInfo::getBabyName, keyword);
        }
        if (status != null) {
            wrapper.eq(BabyInfo::getStatus, status);
        }
        wrapper.orderByDesc(BabyInfo::getCreateTime);
        
        Page<BabyInfo> result = this.page(page, wrapper);
        
        for (BabyInfo baby : result.getRecords()) {
            if (baby.getMemberId() != null) {
                Member member = memberMapper.selectById(baby.getMemberId());
                if (member != null) {
                    baby.setMemberName(member.getMemberName());
                    baby.setMemberPhone(member.getPhone());
                }
            }
            if (baby.getBabyBirthday() != null && baby.getIsBorn() != null && baby.getIsBorn() == 1) {
                Period period = Period.between(baby.getBabyBirthday(), LocalDate.now());
                baby.setAgeMonths(period.getYears() * 12 + period.getMonths());
            }
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public BabyInfo getDetail(Long id) {
        BabyInfo baby = this.getById(id);
        if (baby != null && baby.getMemberId() != null) {
            Member member = memberMapper.selectById(baby.getMemberId());
            if (member != null) {
                baby.setMemberName(member.getMemberName());
                baby.setMemberPhone(member.getPhone());
            }
        }
        if (baby != null && baby.getBabyBirthday() != null && baby.getIsBorn() != null && baby.getIsBorn() == 1) {
            Period period = Period.between(baby.getBabyBirthday(), LocalDate.now());
            baby.setAgeMonths(period.getYears() * 12 + period.getMonths());
        }
        return baby;
    }

    @Override
    public List<BabyInfo> getByMemberId(Long memberId) {
        LambdaQueryWrapper<BabyInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BabyInfo::getMemberId, memberId).orderByDesc(BabyInfo::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public Result<BabyInfo> addBabyInfo(BabyInfo babyInfo) {
        babyInfo.setStatus(1);
        this.save(babyInfo);
        return Result.success("添加成功", babyInfo);
    }

    @Override
    public Result<BabyInfo> updateBabyInfo(BabyInfo babyInfo) {
        BabyInfo exist = this.getById(babyInfo.getId());
        if (exist == null) {
            return Result.error("宝宝档案不存在");
        }
        this.updateById(babyInfo);
        return Result.success("更新成功", babyInfo);
    }

    @Override
    public Result<?> deleteBabyInfo(List<Long> ids) {
        this.removeByIds(ids);
        return Result.success("删除成功");
    }
}
