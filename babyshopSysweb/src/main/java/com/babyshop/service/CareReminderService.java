package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.CareReminder;

import java.util.List;

public interface CareReminderService {
    
    PageResult<CareReminder> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, String reminderType, Integer status);
    
    CareReminder getDetail(Long id);
    
    List<CareReminder> getPendingReminders();
    
    List<CareReminder> getByMemberId(Long memberId);
    
    Result<CareReminder> addReminder(CareReminder reminder);
    
    Result<CareReminder> updateReminder(CareReminder reminder);
    
    Result<?> updateStatus(Long id, Integer status);
    
    Result<?> deleteReminder(List<Long> ids);
}
