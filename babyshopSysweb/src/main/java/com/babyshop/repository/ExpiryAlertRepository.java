package com.babyshop.repository;

import com.babyshop.entity.ExpiryAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExpiryAlertRepository extends JpaRepository<ExpiryAlert, Long> {
    
    List<ExpiryAlert> findByIsHandled(Integer isHandled);
    
    List<ExpiryAlert> findByAlertLevel(Integer alertLevel);
    
    List<ExpiryAlert> findByAlertLevelAndIsHandled(Integer alertLevel, Integer isHandled);
    
    List<ExpiryAlert> findByBatchId(Long batchId);
    
    List<ExpiryAlert> findByProductSkuId(Long skuId);
}
