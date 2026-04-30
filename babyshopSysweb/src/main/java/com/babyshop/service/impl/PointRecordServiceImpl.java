package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Member;
import com.babyshop.entity.PointRecord;
import com.babyshop.mapper.MemberMapper;
import com.babyshop.mapper.PointRecordMapper;
import com.babyshop.service.PointRecordService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PointRecordServiceImpl extends ServiceImpl<PointRecordMapper, PointRecord> implements PointRecordService {

    private final MemberMapper memberMapper;

    @Override
    public PageResult<PointRecord> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer type) {
        Page<PointRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(PointRecord::getMemberId, memberId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(PointRecord::getRemark, keyword);
        }
        if (type != null) {
            wrapper.eq(PointRecord::getType, type);
        }
        wrapper.orderByDesc(PointRecord::getCreateTime);
        
        Page<PointRecord> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public PointRecord getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<PointRecord> getByMemberId(Long memberId) {
        LambdaQueryWrapper<PointRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointRecord::getMemberId, memberId).orderByDesc(PointRecord::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<PointRecord> addPointRecord(PointRecord record) {
        if (record.getMemberId() == null) {
            return Result.error("会员ID不能为空");
        }
        if (record.getPoints() == null || record.getPoints() == 0) {
            return Result.error("积分数额不能为0");
        }
        if (record.getType() == null) {
            record.setType(1);
        }
        
        Member member = memberMapper.selectById(record.getMemberId());
        if (member == null) {
            return Result.error("会员不存在");
        }
        
        if (record.getType() == 2) {
            if (member.getAvailablePoints() == null || member.getAvailablePoints() < record.getPoints()) {
                return Result.error("积分不足");
            }
            member.setAvailablePoints(member.getAvailablePoints() - record.getPoints());
        } else {
            member.setAvailablePoints((member.getAvailablePoints() == null ? 0 : member.getAvailablePoints()) + record.getPoints());
            if (member.getTotalPoints() != null) {
                member.setTotalPoints(member.getTotalPoints() + record.getPoints());
            } else {
                member.setTotalPoints(record.getPoints());
            }
        }
        
        this.save(record);
        memberMapper.updateById(member);
        
        return Result.success("积分操作成功", record);
    }
}
