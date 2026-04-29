package com.babyshop.service;

import com.babyshop.entity.Member;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface MemberService {
    
    Optional<Member> findById(Long id);
    
    Optional<Member> findByMemberNo(String memberNo);
    
    Optional<Member> findByPhone(String phone);
    
    List<Member> findAll();
    
    List<Member> findByStatus(Integer status);
    
    List<Member> searchByKeyword(String keyword);
    
    Member save(Member member);
    
    void deleteById(Long id);
    
    boolean existsByMemberNo(String memberNo);
    
    boolean existsByPhone(String phone);
    
    Member createMember(Member member);
    
    Member updateMember(Long id, Member member);
    
    boolean recharge(Long memberId, BigDecimal amount);
    
    boolean deductBalance(Long memberId, BigDecimal amount);
    
    boolean addPoints(Long memberId, Integer points);
    
    boolean deductPoints(Long memberId, Integer points);
    
    BigDecimal getPointsDeductionAmount(Integer points);
    
    String generateMemberNo();
}
