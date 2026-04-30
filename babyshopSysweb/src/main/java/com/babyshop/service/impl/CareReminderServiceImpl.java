package com.babyshop.service.impl;

import cn.hutool.core.util.StrUtil;
import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.CareReminder;
import com.babyshop.entity.Member;
import com.babyshop.mapper.CareReminderMapper;
import com.babyshop.mapper.MemberMapper;
import com.babyshop.service.CareReminderService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CareReminderServiceImpl extends ServiceImpl<CareReminderMapper, CareReminder> implements CareReminderService {

    private final MemberMapper memberMapper;

    @Override
    public PageResult<CareReminder> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, String reminderType, Integer status) {
        Page<CareReminder> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CareReminder> wrapper = new LambdaQueryWrapper<>();
        
        if (memberId != null) {
            wrapper.eq(CareReminder::getMemberId, memberId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(CareReminder::getTitle, keyword)
                    .or().like(CareReminder::getContent, keyword);
        }
        if (StrUtil.isNotBlank(reminderType)) {
            wrapper.eq(CareReminder::getReminderType, reminderType);
        }
        if (status != null) {
            wrapper.eq(CareReminder::getStatus, status);
        }
        wrapper.orderByAsc(CareReminder::getReminderTime);
        
        Page<CareReminder> result = this.page(page, wrapper);
        
        for (CareReminder reminder : result.getRecords()) {
            if (reminder.getMemberId() != null) {
                Member member = memberMapper.selectById(reminder.getMemberId());
                if (member != null) {
                    reminder.setMemberName(member.getMemberName());
                    reminder.setMemberPhone(member.getPhone());
                }
            }
        }
        
        return new PageResult<>(result.getTotal(), result.getRecords(), pageNum, pageSize);
    }

    @Override
    public CareReminder getDetail(Long id) {
        CareReminder reminder = this.getById(id);
        if (reminder != null && reminder.getMemberId() != null) {
            Member member = memberMapper.selectById(reminder.getMemberId());
            if (member != null) {
                reminder.setMemberName(member.getMemberName());
                reminder.setMemberPhone(member.getPhone());
            }
        }
        return reminder;
    }

    @Override
    public List<CareReminder> getPendingReminders() {
        LocalDate today = LocalDate.now();
        LambdaQueryWrapper<CareReminder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CareReminder::getStatus, 0)
                .le(CareReminder::getReminderTime, today.plusDays(7))
                .orderByAsc(CareReminder::getReminderTime);
        return this.list(wrapper);
    }

    @Override
    public List<CareReminder> getByMemberId(Long memberId) {
        LambdaQueryWrapper<CareReminder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CareReminder::getMemberId, memberId).orderByDesc(CareReminder::getReminderTime);
        return this.list(wrapper);
    }

    @Override
    public Result<CareReminder> addReminder(CareReminder reminder) {
        if (StrUtil.isBlank(reminder.getTitle())) {
            return Result.error("提醒标题不能为空");
        }
        if (reminder.getReminderTime() == null) {
            reminder.setReminderTime(LocalDate.now().plusDays(1));
        }
        if (reminder.getStatus() == null) {
            reminder.setStatus(0);
        }
        
        this.save(reminder);
        return Result.success("添加成功", reminder);
    }

    @Override
    public Result<CareReminder> updateReminder(CareReminder reminder) {
        CareReminder exist = this.getById(reminder.getId());
        if (exist == null) {
            return Result.error("提醒不存在");
        }
        this.updateById(reminder);
        return Result.success("更新成功", reminder);
    }

    @Override
    public Result<?> updateStatus(Long id, Integer status) {
        CareReminder reminder = this.getById(id);
        if (reminder == null) {
            return Result.error("提醒不存在");
        }
        reminder.setStatus(status);
        this.updateById(reminder);
        return Result.success();
    }

    @Override
    public Result<?> deleteReminder(List<Long> ids) {
        this.removeByIds(ids);
        return Result.success("删除成功");
    }
}
