package com.babyshop.repository;

import com.babyshop.entity.ReturnRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReturnRecordRepository extends JpaRepository<ReturnRecord, Long> {
    
    Optional<ReturnRecord> findByReturnNo(String returnNo);
    
    List<ReturnRecord> findByOrderId(Long orderId);
    
    List<ReturnRecord> findByOrderNo(String orderNo);
    
    List<ReturnRecord> findByReturnStatus(Integer returnStatus);
}
