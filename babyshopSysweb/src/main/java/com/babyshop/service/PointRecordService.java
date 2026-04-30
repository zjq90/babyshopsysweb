package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.PointRecord;

import java.util.List;

public interface PointRecordService {
    
    PageResult<PointRecord> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer type);
    
    PointRecord getDetail(Long id);
    
    List<PointRecord> getByMemberId(Long memberId);
    
    Result<PointRecord> addPointRecord(PointRecord record);
}
