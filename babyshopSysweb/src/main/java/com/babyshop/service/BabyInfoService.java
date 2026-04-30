package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.BabyInfo;

import java.util.List;

public interface BabyInfoService {
    
    PageResult<BabyInfo> getPage(Integer pageNum, Integer pageSize, Long memberId, String keyword, Integer status);
    
    BabyInfo getDetail(Long id);
    
    List<BabyInfo> getByMemberId(Long memberId);
    
    Result<BabyInfo> addBabyInfo(BabyInfo babyInfo);
    
    Result<BabyInfo> updateBabyInfo(BabyInfo babyInfo);
    
    Result<?> deleteBabyInfo(List<Long> ids);
}
