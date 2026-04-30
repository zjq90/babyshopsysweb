package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Member;
import com.babyshop.entity.RechargeRecord;
import com.babyshop.mapper.MemberMapper;
import com.babyshop.mapper.RechargeRecordMapper;
import com.babyshop.service.RechargeRecordService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RechargeRecordServiceImpl extends ServiceImpl<RechargeRecordMapper, RechargeRecord> implements RechargeRecordService {

    private final MemberMapper memberMapper;

    @Override
    public PageResult<RechargeRecord> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer type, Integer status) {
        Page<RechargeRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<RechargeRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(RechargeRecord::getMemberId, memberId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(RechargeRecord::getRechargeNo, keyword);
        }
        if (type != null) {
            wrapper.eq(RechargeRecord::getType, type);
        }
        if (status != null) {
            wrapper.eq(RechargeRecord::getStatus, status);
        }
        wrapper.orderByDesc(RechargeRecord::getCreateTime);
        
        Page<RechargeRecord> result = this.page(page, wrapper);
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public RechargeRecord getDetail(Long id) {
        return this.getById(id);
    }

    @Override
    public List<RechargeRecord> getByMemberId(Long memberId) {
        LambdaQueryWrapper<RechargeRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RechargeRecord::getMemberId, memberId).orderByDesc(RechargeRecord::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<RechargeRecord> addRecharge(RechargeRecord record) {
        if (record.getMemberId() == null) {
            return Result.error("会员ID不能为空");
        }
        if (record.getRechargeAmount() == null || record.getRechargeAmount().compareTo(BigDecimal.ZERO) <= 0) {
            return Result.error("充值金额必须大于0");
        }
        
        Member member = memberMapper.selectById(record.getMemberId());
        if (member == null) {
            return Result.error("会员不存在");
        }
        
        if (record.getBonusAmount() == null) {
            record.setBonusAmount(BigDecimal.ZERO);
        }
        if (record.getType() == null) {
            record.setType(1);
        }
        
        record.setStatus(1);
        this.save(record);
        
        BigDecimal totalAdd = record.getRechargeAmount().add(record.getBonusAmount());
        member.setTotalBalance(member.getTotalBalance() == null ? totalAdd : member.getTotalBalance().add(totalAdd));
        member.setTotalRecharge(member.getTotalRecharge() == null ? record.getRechargeAmount() : member.getTotalRecharge().add(record.getRechargeAmount()));
        memberMapper.updateById(member);
        
        return Result.success("充值成功", record);
    }

    @Override
    public Result<?> updateStatus(Long id, Integer status) {
        RechargeRecord record = this.getById(id);
        if (record == null) {
            return Result.error("充值记录不存在");
        }
        record.setStatus(status);
        this.updateById(record);
        return Result.success();
    }
}
