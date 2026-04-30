package com.babyshop.repository;

import com.babyshop.entity.ExpiredProductProcess;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExpiredProductProcessRepository extends JpaRepository<ExpiredProductProcess, Long> {
    
    Optional<ExpiredProductProcess> findByProcessNo(String processNo);
    
    List<ExpiredProductProcess> findByExpiredProductId(Long expiredProductId);
    
    List<ExpiredProductProcess> findByBatchId(Long batchId);
    
    List<ExpiredProductProcess> findByProductSkuId(Long productSkuId);
    
    List<ExpiredProductProcess> findByProductId(Long productId);
    
    List<ExpiredProductProcess> findByProcessType(Integer processType);
    
    List<ExpiredProductProcess> findBySupplier(String supplier);
    
    List<ExpiredProductProcess> findByProcessDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<ExpiredProductProcess> findByImportBatchNo(String importBatchNo);
    
    List<ExpiredProductProcess> findByIsImported(Integer isImported);
    
    List<ExpiredProductProcess> findByStatus(Integer status);
    
    @Query("SELECT p FROM ExpiredProductProcess p WHERE p.processDate BETWEEN ?1 AND ?2 ORDER BY p.processDate DESC")
    List<ExpiredProductProcess> findByDateRange(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(p.quantity) FROM ExpiredProductProcess p WHERE p.processType = ?1 AND p.processDate BETWEEN ?2 AND ?3")
    Integer sumQuantityByProcessTypeAndDateRange(Integer processType, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(p.totalCost) FROM ExpiredProductProcess p WHERE p.processType = ?1 AND p.processDate BETWEEN ?2 AND ?3")
    java.math.BigDecimal sumTotalCostByProcessTypeAndDateRange(Integer processType, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(p.refundAmount) FROM ExpiredProductProcess p WHERE p.processType = ?1 AND p.processDate BETWEEN ?2 AND ?3")
    java.math.BigDecimal sumRefundAmountByProcessTypeAndDateRange(Integer processType, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT COUNT(DISTINCT p.importBatchNo) FROM ExpiredProductProcess p WHERE p.isImported = 1")
    Long countImportBatches();
    
    @Query("SELECT DISTINCT p.importBatchNo FROM ExpiredProductProcess p WHERE p.isImported = 1 ORDER BY p.createTime DESC")
    List<String> findAllImportBatchNos();
}
