package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.RechargeRecord;

import java.util.List;

public interface RechargeRecordService {
    
    PageResult<RechargeRecord> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer type, Integer status);
    
    RechargeRecord getDetail(Long id);
    
    List<RechargeRecord> getByMemberId(Long memberId);
    
    Result<RechargeRecord> addRecharge(RechargeRecord record);
    
    Result<?> updateStatus(Long id, Integer status);
}
