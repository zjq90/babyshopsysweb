package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.ParentingKnowledge;

import java.util.List;

public interface ParentingKnowledgeService {
    
    PageResult<ParentingKnowledge> getPage(Integer pageNum, Integer pageSize, String keyword, String category, Integer status);
    
    ParentingKnowledge getDetail(Long id);
    
    List<ParentingKnowledge> getByAgeRange(Integer startAge, Integer endAge);
    
    List<ParentingKnowledge> getHotKnowledge();
    
    Result<ParentingKnowledge> addKnowledge(ParentingKnowledge knowledge);
    
    Result<ParentingKnowledge> updateKnowledge(ParentingKnowledge knowledge);
    
    Result<?> deleteKnowledge(List<Long> ids);
}
