package com.babyshop.service;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Member;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface MemberService extends IService<Member> {
    
    PageResult<Member> getPage(Integer pageNum, Integer pageSize, String keyword, Long levelId, Integer status);
    
    Member getDetail(Long id);
    
    Result<Member> addMember(Member member);
    
    Result<Member> updateMember(Member member);
    
    Result<?> deleteMember(List<Long> ids);
    
    Result<Member> getByPhone(String phone);
    
    Result<?> updatePoints(Long memberId, Integer points, String type, String description);
    
    Result<?> updateBalance(Long memberId, java.math.BigDecimal amount, String type);
}
