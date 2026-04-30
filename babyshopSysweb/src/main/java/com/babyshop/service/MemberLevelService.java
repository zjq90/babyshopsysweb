package com.babyshop.service;

import com.babyshop.common.Result;
import com.babyshop.entity.MemberLevel;

import java.util.List;

public interface MemberLevelService {
    
    List<MemberLevel> getAllLevels();
    
    MemberLevel getDetail(Long id);
    
    MemberLevel getDefaultLevel();
    
    Result<MemberLevel> addLevel(MemberLevel level);
    
    Result<MemberLevel> updateLevel(MemberLevel level);
    
    Result<?> deleteLevel(Long id);
}
