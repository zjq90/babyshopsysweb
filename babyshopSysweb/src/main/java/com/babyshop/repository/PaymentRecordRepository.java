package com.babyshop.repository;

import com.babyshop.entity.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
    
    List<PaymentRecord> findByOrderId(Long orderId);
    
    List<PaymentRecord> findByOrderNo(String orderNo);
    
    List<PaymentRecord> findByPaymentMethod(Integer paymentMethod);
    
    List<PaymentRecord> findByPaymentStatus(Integer paymentStatus);
    
    Optional<PaymentRecord> findByTransactionId(String transactionId);
}
