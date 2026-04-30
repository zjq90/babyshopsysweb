package com.babyshop.service;

import com.babyshop.entity.ExpiredProduct;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpiredProductService {
    
    Optional<ExpiredProduct> findById(Long id);
    
    List<ExpiredProduct> findAll();
    
    List<ExpiredProduct> findByIsProcessed(Integer isProcessed);
    
    List<ExpiredProduct> findUnhandledExpiredProducts();
    
    List<ExpiredProduct> findByBatchId(Long batchId);
    
    List<ExpiredProduct> findByProductId(Long productId);
    
    List<ExpiredProduct> findBySupplier(String supplier);
    
    List<ExpiredProduct> findByExpiredDateBetween(LocalDate startDate, LocalDate endDate);
    
    ExpiredProduct save(ExpiredProduct expiredProduct);
    
    void deleteById(Long id);
    
    void checkAndCreateExpiredProducts();
    
    void autoOffShelfExpiredProducts();
    
    ExpiredProduct processExpiredProduct(Long id, Integer processedQuantity);
    
    List<ExpiredProduct> searchExpiredProducts(String keyword, LocalDate startDate, LocalDate endDate, Integer isProcessed);
    
    Long countUnhandledExpiredProducts();
    
    Integer sumRemainingQuantityUnhandled();
    
    java.math.BigDecimal getTotalLossByDateRange(LocalDate startDate, LocalDate endDate);
}
