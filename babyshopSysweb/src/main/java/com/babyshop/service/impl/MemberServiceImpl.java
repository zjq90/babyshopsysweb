package com.babyshop.service.impl;

import com.babyshop.entity.Member;
import com.babyshop.entity.SystemConfig;
import com.babyshop.repository.MemberRepository;
import com.babyshop.repository.SystemConfigRepository;
import com.babyshop.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class MemberServiceImpl implements MemberService {
    
    @Autowired
    private MemberRepository memberRepository;
    
    @Autowired
    private SystemConfigRepository configRepository;
    
    @Override
    public Optional<Member> findById(Long id) {
        return memberRepository.findById(id);
    }
    
    @Override
    public Optional<Member> findByMemberNo(String memberNo) {
        return memberRepository.findByMemberNo(memberNo);
    }
    
    @Override
    public Optional<Member> findByPhone(String phone) {
        return memberRepository.findByPhone(phone);
    }
    
    @Override
    public List<Member> findAll() {
        return memberRepository.findAll();
    }
    
    @Override
    public List<Member> findByStatus(Integer status) {
        return memberRepository.findByStatus(status);
    }
    
    @Override
    public List<Member> searchByKeyword(String keyword) {
        return memberRepository.searchByKeyword(keyword);
    }
    
    @Override
    public Member save(Member member) {
        return memberRepository.save(member);
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        memberRepository.deleteById(id);
    }
    
    @Override
    public boolean existsByMemberNo(String memberNo) {
        return memberRepository.existsByMemberNo(memberNo);
    }
    
    @Override
    public boolean existsByPhone(String phone) {
        return memberRepository.existsByPhone(phone);
    }
    
    @Override
    @Transactional
    public Member createMember(Member member) {
        if (member.getPhone() != null && existsByPhone(member.getPhone())) {
            throw new RuntimeException("手机号已绑定会员");
        }
        
        String memberNo = generateMemberNo();
        while (existsByMemberNo(memberNo)) {
            memberNo = generateMemberNo();
        }
        member.setMemberNo(memberNo);
        
        member.setStatus(member.getStatus() != null ? member.getStatus() : 1);
        member.setLevel(member.getLevel() != null ? member.getLevel() : 1);
        member.setBalance(member.getBalance() != null ? member.getBalance() : BigDecimal.ZERO);
        member.setPoints(member.getPoints() != null ? member.getPoints() : 0);
        
        return memberRepository.save(member);
    }
    
    @Override
    @Transactional
    public Member updateMember(Long id, Member member) {
        Optional<Member> existingMemberOpt = memberRepository.findById(id);
        if (!existingMemberOpt.isPresent()) {
            throw new RuntimeException("会员不存在");
        }
        Member existingMember = existingMemberOpt.get();
        
        if (member.getName() != null) {
            existingMember.setName(member.getName());
        }
        if (member.getPhone() != null && !member.getPhone().equals(existingMember.getPhone())) {
            if (existsByPhone(member.getPhone())) {
                throw new RuntimeException("手机号已被绑定");
            }
            existingMember.setPhone(member.getPhone());
        }
        if (member.getGender() != null) {
            existingMember.setGender(member.getGender());
        }
        if (member.getBirthday() != null) {
            existingMember.setBirthday(member.getBirthday());
        }
        if (member.getStatus() != null) {
            existingMember.setStatus(member.getStatus());
        }
        if (member.getLevel() != null) {
            existingMember.setLevel(member.getLevel());
        }
        
        return memberRepository.save(existingMember);
    }
    
    @Override
    @Transactional
    public boolean recharge(Long memberId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        int result = memberRepository.addBalance(memberId, amount);
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean deductBalance(Long memberId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        int result = memberRepository.deductBalance(memberId, amount);
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean addPoints(Long memberId, Integer points) {
        if (points <= 0) {
            return false;
        }
        int result = memberRepository.addPoints(memberId, points);
        return result > 0;
    }
    
    @Override
    @Transactional
    public boolean deductPoints(Long memberId, Integer points) {
        if (points <= 0) {
            return false;
        }
        int result = memberRepository.deductPoints(memberId, points);
        return result > 0;
    }
    
    @Override
    public BigDecimal getPointsDeductionAmount(Integer points) {
        if (points == null || points <= 0) {
            return BigDecimal.ZERO;
        }
        
        int rate = 100;
        Optional<SystemConfig> configOpt = configRepository.findByConfigKey("payment.points.rate");
        if (configOpt.isPresent()) {
            try {
                rate = Integer.parseInt(configOpt.get().getConfigValue());
            } catch (NumberFormatException e) {
                rate = 100;
            }
        }
        
        return new BigDecimal(points).divide(new BigDecimal(rate), 2, BigDecimal.ROUND_HALF_UP);
    }
    
    @Override
    public String generateMemberNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePrefix = LocalDateTime.now().format(formatter);
        String random = String.format("%04d", new Random().nextInt(10000));
        
        return "HY" + datePrefix + random;
    }
}
