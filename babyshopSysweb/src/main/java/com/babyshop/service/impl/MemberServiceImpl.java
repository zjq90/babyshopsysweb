package com.babyshop.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Member;
import com.babyshop.entity.MemberLevel;
import com.babyshop.entity.PointRecord;
import com.babyshop.mapper.MemberLevelMapper;
import com.babyshop.mapper.MemberMapper;
import com.babyshop.mapper.PointRecordMapper;
import com.babyshop.service.MemberService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private final MemberLevelMapper memberLevelMapper;
    private final PointRecordMapper pointRecordMapper;

    @Override
    public PageResult<Member> getPage(Integer pageNum, Integer pageSize, String keyword, Long levelId, Integer status) {
        Page<Member> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Member::getMemberName, keyword)
                    .or().like(Member::getPhone, keyword)
                    .or().like(Member::getMemberNo, keyword));
        }
        if (levelId != null) {
            wrapper.eq(Member::getLevelId, levelId);
        }
        if (status != null) {
            wrapper.eq(Member::getStatus, status);
        }
        wrapper.orderByDesc(Member::getCreateTime);
        
        Page<Member> result = this.page(page, wrapper);
        
        for (Member member : result.getRecords()) {
            if (member.getLevelId() != null) {
                MemberLevel level = memberLevelMapper.selectById(member.getLevelId());
                if (level != null) {
                    member.setLevelName(level.getLevelName());
                    member.setDiscountRate(level.getDiscountRate());
                }
            }
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public Member getDetail(Long id) {
        Member member = this.getById(id);
        if (member != null && member.getLevelId() != null) {
            MemberLevel level = memberLevelMapper.selectById(member.getLevelId());
            if (level != null) {
                member.setLevelName(level.getLevelName());
                member.setDiscountRate(level.getDiscountRate());
            }
        }
        return member;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Member> addMember(Member member) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, member.getPhone());
        Member exist = this.getOne(wrapper);
        if (exist != null) {
            return Result.error("该手机号已被注册");
        }
        
        String memberNo = "M" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) 
                + IdUtil.getSnowflakeNextIdStr().substring(8, 14);
        member.setMemberNo(memberNo);
        
        if (member.getLevelId() == null) {
            LambdaQueryWrapper<MemberLevel> levelWrapper = new LambdaQueryWrapper<>();
            levelWrapper.orderByAsc(MemberLevel::getMinPoints).last("LIMIT 1");
            MemberLevel defaultLevel = memberLevelMapper.selectOne(levelWrapper);
            if (defaultLevel != null) {
                member.setLevelId(defaultLevel.getId());
            }
        }
        
        member.setTotalPoints(0);
        member.setAvailablePoints(0);
        member.setTotalBalance(BigDecimal.ZERO);
        member.setTotalRecharge(BigDecimal.ZERO);
        member.setTotalConsume(BigDecimal.ZERO);
        member.setConsumeCount(0);
        member.setStatus(1);
        
        this.save(member);
        return Result.success("注册成功", member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Member> updateMember(Member member) {
        Member exist = this.getById(member.getId());
        if (exist == null) {
            return Result.error("会员不存在");
        }
        
        if (!exist.getPhone().equals(member.getPhone())) {
            LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Member::getPhone, member.getPhone()).ne(Member::getId, member.getId());
            Member phoneExist = this.getOne(wrapper);
            if (phoneExist != null) {
                return Result.error("该手机号已被使用");
            }
        }
        
        this.updateById(member);
        return Result.success("更新成功", member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> deleteMember(List<Long> ids) {
        this.removeByIds(ids);
        return Result.success("删除成功");
    }

    @Override
    public Result<Member> getByPhone(String phone) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, phone);
        Member member = this.getOne(wrapper);
        
        if (member != null && member.getLevelId() != null) {
            MemberLevel level = memberLevelMapper.selectById(member.getLevelId());
            if (level != null) {
                member.setLevelName(level.getLevelName());
                member.setDiscountRate(level.getDiscountRate());
            }
        }
        
        return Result.success(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updatePoints(Long memberId, Integer points, String type, String description) {
        Member member = this.getById(memberId);
        if (member == null) {
            return Result.error("会员不存在");
        }
        
        int currentAvailablePoints = member.getAvailablePoints() == null ? 0 : member.getAvailablePoints();
        int currentTotalPoints = member.getTotalPoints() == null ? 0 : member.getTotalPoints();
        int newPoints = currentAvailablePoints + points;
        if (newPoints < 0) {
            return Result.error("积分不足");
        }
        
        member.setAvailablePoints(newPoints);
        if (points > 0) {
            member.setTotalPoints(currentTotalPoints + points);
        }
        this.updateById(member);
        
        PointRecord record = new PointRecord();
        record.setRecordNo("PR" + IdUtil.getSnowflakeNextIdStr());
        record.setMemberId(memberId);
        record.setType(points > 0 ? 1 : 2);
        record.setPoints(Math.abs(points));
        record.setBalancePoints(newPoints);
        record.setSourceType(type);
        record.setDescription(description);
        record.setStatus(1);
        pointRecordMapper.insert(record);
        
        return Result.success();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<?> updateBalance(Long memberId, BigDecimal amount, String type) {
        Member member = this.getById(memberId);
        if (member == null) {
            return Result.error("会员不存在");
        }
        
        BigDecimal currentBalance = member.getTotalBalance() == null ? BigDecimal.ZERO : member.getTotalBalance();
        BigDecimal currentRecharge = member.getTotalRecharge() == null ? BigDecimal.ZERO : member.getTotalRecharge();
        BigDecimal newBalance = currentBalance.add(amount);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            return Result.error("余额不足");
        }
        
        member.setTotalBalance(newBalance);
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            member.setTotalRecharge(currentRecharge.add(amount));
        }
        this.updateById(member);
        
        return Result.success();
    }
}
