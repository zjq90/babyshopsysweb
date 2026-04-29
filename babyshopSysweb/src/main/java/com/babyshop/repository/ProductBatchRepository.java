package com.babyshop.repository;

import com.babyshop.entity.ProductBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ProductBatchRepository extends JpaRepository<ProductBatch, Long> {
    
    List<ProductBatch> findByProductSkuId(Long productSkuId);
    
    Optional<ProductBatch> findByBatchNo(String batchNo);
    
    List<ProductBatch> findByStatus(Integer status);
    
    @Query("SELECT b FROM ProductBatch b WHERE b.expiryDate <= ?1 AND b.expiryDate IS NOT NULL AND b.status = 1")
    List<ProductBatch> findExpiringBatches(LocalDate expiryThreshold);
    
    @Query("SELECT b FROM ProductBatch b WHERE b.expiryDate <= ?1 AND b.expiryDate > ?2 AND b.status = 1")
    List<ProductBatch> findBatchesExpiringBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT b FROM ProductBatch b WHERE b.productSkuId = ?1 AND b.status = 1 ORDER BY b.expiryDate ASC")
    List<ProductBatch> findValidBatchesBySkuId(Long skuId);
}
