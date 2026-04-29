package com.babyshop.service.impl;

import com.babyshop.entity.ExpiryAlert;
import com.babyshop.entity.ProductBatch;
import com.babyshop.entity.SystemConfig;
import com.babyshop.repository.ExpiryAlertRepository;
import com.babyshop.repository.ProductBatchRepository;
import com.babyshop.repository.SystemConfigRepository;
import com.babyshop.service.ExpiryAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

@Service
public class ExpiryAlertServiceImpl implements ExpiryAlertService {
    
    @Autowired
    private ExpiryAlertRepository alertRepository;
    
    @Autowired
    private ProductBatchRepository batchRepository;
    
    @Autowired
    private SystemConfigRepository configRepository;
    
    @Override
    public Optional<ExpiryAlert> findById(Long id) {
        return alertRepository.findById(id);
    }
    
    @Override
    public List<ExpiryAlert> findAll() {
        return alertRepository.findAll();
    }
    
    @Override
    public List<ExpiryAlert> findByIsHandled(Integer isHandled) {
        return alertRepository.findByIsHandled(isHandled);
    }
    
    @Override
    public List<ExpiryAlert> findByAlertLevel(Integer alertLevel) {
        return alertRepository.findByAlertLevel(alertLevel);
    }
    
    @Override
    public List<ExpiryAlert> findUnhandledAlerts() {
        return alertRepository.findByIsHandled(0);
    }
    
    @Override
    public List<ExpiryAlert> findCriticalAlerts() {
        return alertRepository.findByAlertLevelAndIsHandled(2, 0);
    }
    
    @Override
    public ExpiryAlert save(ExpiryAlert alert) {
        return alertRepository.save(alert);
    }
    
    @Override
    @Transactional
    public void deleteById(Long id) {
        alertRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void checkAndGenerateAlerts() {
        int alertDays = 30;
        int criticalDays = 7;
        
        Optional<SystemConfig> alertDaysConfig = configRepository.findByConfigKey("system.expiry.alert_days");
        if (alertDaysConfig.isPresent()) {
            try {
                alertDays = Integer.parseInt(alertDaysConfig.get().getConfigValue());
            } catch (NumberFormatException e) {
                alertDays = 30;
            }
        }
        
        Optional<SystemConfig> criticalDaysConfig = configRepository.findByConfigKey("system.expiry.critical_days");
        if (criticalDaysConfig.isPresent()) {
            try {
                criticalDays = Integer.parseInt(criticalDaysConfig.get().getConfigValue());
            } catch (NumberFormatException e) {
                criticalDays = 7;
            }
        }
        
        LocalDate today = LocalDate.now();
        LocalDate alertThreshold = today.plusDays(alertDays);
        LocalDate criticalThreshold = today.plusDays(criticalDays);
        
        List<ProductBatch> expiringBatches = batchRepository.findExpiringBatches(alertThreshold);
        
        for (ProductBatch batch : expiringBatches) {
            if (batch.getExpiryDate() == null) continue;
            
            long daysRemaining = ChronoUnit.DAYS.between(today, batch.getExpiryDate());
            
            List<ExpiryAlert> existingAlerts = alertRepository.findByBatchId(batch.getId());
            boolean hasUnhandledAlert = existingAlerts.stream()
                    .anyMatch(a -> a.getIsHandled() == 0);
            
            if (hasUnhandledAlert) continue;
            
            ExpiryAlert alert = new ExpiryAlert();
            alert.setBatchId(batch.getId());
            alert.setProductSkuId(batch.getProductSkuId());
            alert.setDaysRemaining((int) daysRemaining);
            alert.setAlertTime(LocalDateTime.now());
            alert.setIsHandled(0);
            
            if (daysRemaining <= criticalDays) {
                alert.setAlertLevel(2);
            } else if (daysRemaining <= alertDays) {
                alert.setAlertLevel(1);
            }
            
            alertRepository.save(alert);
        }
    }
    
    @Override
    @Transactional
    public ExpiryAlert handleAlert(Long id, String note) {
        Optional<ExpiryAlert> alertOpt = alertRepository.findById(id);
        if (!alertOpt.isPresent()) {
            throw new RuntimeException("预警不存在");
        }
        
        ExpiryAlert alert = alertOpt.get();
        alert.setIsHandled(1);
        alert.setHandleTime(LocalDateTime.now());
        alert.setHandleNote(note);
        
        return alertRepository.save(alert);
    }
    
    @Override
    public List<ProductBatch> findExpiringBatches(int days) {
        LocalDate today = LocalDate.now();
        LocalDate threshold = today.plusDays(days);
        return batchRepository.findExpiringBatches(threshold);
    }
}
