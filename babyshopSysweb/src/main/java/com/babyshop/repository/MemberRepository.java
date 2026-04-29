package com.babyshop.repository;

import com.babyshop.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface MemberRepository extends JpaRepository<Member, Long> {
    
    Optional<Member> findByMemberNo(String memberNo);
    
    Optional<Member> findByPhone(String phone);
    
    List<Member> findByStatus(Integer status);
    
    List<Member> findByLevel(Integer level);
    
    @Query("SELECT m FROM Member m WHERE m.memberNo LIKE %?1% OR m.name LIKE %?1% OR m.phone LIKE %?1%")
    List<Member> searchByKeyword(String keyword);
    
    @Modifying
    @Transactional
    @Query("UPDATE Member m SET m.balance = m.balance + ?2 WHERE m.id = ?1")
    int addBalance(Long memberId, java.math.BigDecimal amount);
    
    @Modifying
    @Transactional
    @Query("UPDATE Member m SET m.balance = m.balance - ?2 WHERE m.id = ?1 AND m.balance >= ?2")
    int deductBalance(Long memberId, java.math.BigDecimal amount);
    
    @Modifying
    @Transactional
    @Query("UPDATE Member m SET m.points = m.points + ?2 WHERE m.id = ?1")
    int addPoints(Long memberId, Integer points);
    
    @Modifying
    @Transactional
    @Query("UPDATE Member m SET m.points = m.points - ?2 WHERE m.id = ?1 AND m.points >= ?2")
    int deductPoints(Long memberId, Integer points);
    
    boolean existsByMemberNo(String memberNo);
    
    boolean existsByPhone(String phone);
}
