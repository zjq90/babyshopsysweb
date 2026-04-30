package com.babyshop.repository;

import com.babyshop.entity.ExpiredProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpiredProductRepository extends JpaRepository<ExpiredProduct, Long> {
    
    List<ExpiredProduct> findByIsProcessed(Integer isProcessed);
    
    List<ExpiredProduct> findByStatus(Integer status);
    
    List<ExpiredProduct> findByBatchId(Long batchId);
    
    List<ExpiredProduct> findByProductSkuId(Long productSkuId);
    
    List<ExpiredProduct> findByProductId(Long productId);
    
    List<ExpiredProduct> findBySupplier(String supplier);
    
    List<ExpiredProduct> findByExpiredDateBetween(LocalDate startDate, LocalDate endDate);
    
    Optional<ExpiredProduct> findByBatchIdAndIsProcessed(Long batchId, Integer isProcessed);
    
    @Query("SELECT e FROM ExpiredProduct e WHERE e.remainingQuantity > 0 AND e.isProcessed = 0")
    List<ExpiredProduct> findUnhandledExpiredProducts();
    
    @Query("SELECT e FROM ExpiredProduct e WHERE e.expiredDate <= ?1 AND e.isProcessed = 0")
    List<ExpiredProduct> findExpiredProductsBefore(LocalDate date);
    
    @Query("SELECT SUM(e.totalCost) FROM ExpiredProduct e WHERE e.expiredDate BETWEEN ?1 AND ?2")
    java.math.BigDecimal sumTotalCostByDateRange(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT COUNT(e) FROM ExpiredProduct e WHERE e.isProcessed = 0")
    Long countUnhandledExpiredProducts();
    
    @Query("SELECT SUM(e.remainingQuantity) FROM ExpiredProduct e WHERE e.isProcessed = 0")
    Integer sumRemainingQuantityUnhandled();
}
