package com.babyshop.service;

import com.babyshop.entity.ExpiryAlert;
import com.babyshop.entity.ProductBatch;

import java.util.List;
import java.util.Optional;

public interface ExpiryAlertService {
    
    Optional<ExpiryAlert> findById(Long id);
    
    List<ExpiryAlert> findAll();
    
    List<ExpiryAlert> findByIsHandled(Integer isHandled);
    
    List<ExpiryAlert> findByAlertLevel(Integer alertLevel);
    
    List<ExpiryAlert> findUnhandledAlerts();
    
    List<ExpiryAlert> findCriticalAlerts();
    
    ExpiryAlert save(ExpiryAlert alert);
    
    void deleteById(Long id);
    
    void checkAndGenerateAlerts();
    
    ExpiryAlert handleAlert(Long id, String note);
    
    List<ProductBatch> findExpiringBatches(int days);
}
