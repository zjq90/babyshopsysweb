package com.babyshop.repository;

import com.babyshop.entity.OperationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    
    List<OperationLog> findByOperatorId(Long operatorId);
    
    List<OperationLog> findByOperationType(String operationType);
    
    List<OperationLog> findByCreateTimeBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    List<OperationLog> findByOperatorIdAndOperationType(Long operatorId, String operationType);
}
