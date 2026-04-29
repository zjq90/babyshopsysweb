package com.babyshop.repository;

import com.babyshop.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    
    List<Inventory> findByProductSkuId(Long productSkuId);
    
    List<Inventory> findByBatchId(Long batchId);
    
    Optional<Inventory> findByProductSkuIdAndBatchId(Long skuId, Long batchId);
    
    @Query("SELECT i FROM Inventory i WHERE i.productSkuId = ?1 AND i.quantity > 0 AND i.status = 1 ORDER BY i.id ASC")
    List<Inventory> findAvailableInventoryBySkuId(Long skuId);
    
    @Query("SELECT i FROM Inventory i WHERE i.quantity <= i.minQuantity AND i.status = 1")
    List<Inventory> findLowInventoryItems();
    
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.quantity = i.quantity - ?2 WHERE i.id = ?1 AND i.quantity >= ?2")
    int deductInventory(Long inventoryId, Integer quantity);
    
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.quantity = i.quantity + ?2 WHERE i.id = ?1")
    int addInventory(Long inventoryId, Integer quantity);
    
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.lockedQuantity = i.lockedQuantity + ?2 WHERE i.id = ?1 AND i.quantity >= i.lockedQuantity + ?2")
    int lockInventory(Long inventoryId, Integer quantity);
    
    @Modifying
    @Transactional
    @Query("UPDATE Inventory i SET i.lockedQuantity = i.lockedQuantity - ?2 WHERE i.id = ?1 AND i.lockedQuantity >= ?2")
    int unlockInventory(Long inventoryId, Integer quantity);
}
