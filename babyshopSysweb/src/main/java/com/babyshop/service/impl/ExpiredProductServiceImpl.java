package com.babyshop.service.impl;

import com.babyshop.entity.*;
import com.babyshop.repository.*;
import com.babyshop.service.ExpiredProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ExpiredProductServiceImpl implements ExpiredProductService {
    
    @Autowired
    private ExpiredProductRepository expiredProductRepository;
    
    @Autowired
    private ProductBatchRepository batchRepository;
    
    @Autowired
    private InventoryRepository inventoryRepository;
    
    @Autowired
    private ProductSkuRepository skuRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public Optional<ExpiredProduct> findById(Long id) {
        return expiredProductRepository.findById(id);
    }
    
    @Override
    public List<ExpiredProduct> findAll() {
        return expiredProductRepository.findAll();
    }
    
    @Override
    public List<ExpiredProduct> findByIsProcessed(Integer isProcessed) {
        return expiredProductRepository.findByIsProcessed(isProcessed);
    }
    
    @Override
    public List<ExpiredProduct> findUnhandledExpiredProducts() {
        return expiredProductRepository.findUnhandledExpiredProducts();
    }
    
    @Override
    public List<ExpiredProduct> findByBatchId(Long batchId) {
        return expiredProductRepository.findByBatchId(batchId);
    }
    
    @Override
    public List<ExpiredProduct> findByProductId(Long productId) {
        return expiredProductRepository.findByProductId(productId);
    }
    
    @Override
    public List<ExpiredProduct> findBySupplier(String supplier) {
        return expiredProductRepository.findBySupplier(supplier);
    }
    
    @Override
    public List<ExpiredProduct> findByExpiredDateBetween(LocalDate startDate, LocalDate endDate) {
        return expiredProductRepository.findByExpiredDateBetween(startDate, endDate);
    }
    
    @Override
    public ExpiredProduct save(ExpiredProduct expiredProduct) {
        return expiredProductRepository.save(expiredProduct);
    }
    
    @Override
    public void deleteById(Long id) {
        expiredProductRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public void checkAndCreateExpiredProducts() {
        LocalDate today = LocalDate.now();
        
        List<ProductBatch> expiredBatches = batchRepository.findExpiringBatches(today);
        
        for (ProductBatch batch : expiredBatches) {
            if (batch.getExpiryDate() == null) continue;
            
            if (batch.getExpiryDate().isAfter(today)) continue;
            
            Optional<ExpiredProduct> existingOpt = expiredProductRepository.findByBatchIdAndIsProcessed(batch.getId(), 0);
            if (existingOpt.isPresent()) continue;
            
            List<Inventory> inventories = inventoryRepository.findByBatchId(batch.getId());
            if (inventories.isEmpty()) continue;
            
            int totalQuantity = inventories.stream()
                .mapToInt(inv -> inv.getQuantity() != null ? inv.getQuantity() : 0)
                .sum();
            
            if (totalQuantity <= 0) continue;
            
            Optional<ProductSku> skuOpt = skuRepository.findById(batch.getProductSkuId());
            if (!skuOpt.isPresent()) continue;
            
            ProductSku sku = skuOpt.get();
            Optional<Product> productOpt = productRepository.findById(sku.getProductId());
            
            ExpiredProduct expiredProduct = new ExpiredProduct();
            expiredProduct.setBatchId(batch.getId());
            expiredProduct.setProductSkuId(batch.getProductSkuId());
            expiredProduct.setProductId(sku.getProductId());
            expiredProduct.setProductName(productOpt.map(Product::getName).orElse("未知商品"));
            expiredProduct.setSkuSpec(sku.getSpecText());
            expiredProduct.setBatchNo(batch.getBatchNo());
            expiredProduct.setExpiryDate(batch.getExpiryDate());
            expiredProduct.setExpiredDate(today);
            expiredProduct.setSupplier(batch.getSupplier());
            expiredProduct.setQuantity(totalQuantity);
            expiredProduct.setRemainingQuantity(totalQuantity);
            expiredProduct.setProcessedQuantity(0);
            expiredProduct.setCostPrice(batch.getPurchasePrice() != null ? batch.getPurchasePrice() : sku.getCostPrice());
            
            BigDecimal costPrice = batch.getPurchasePrice() != null ? batch.getPurchasePrice() : 
                (sku.getCostPrice() != null ? sku.getCostPrice() : BigDecimal.ZERO);
            expiredProduct.setTotalCost(costPrice.multiply(BigDecimal.valueOf(totalQuantity)));
            
            expiredProduct.setStatus(1);
            expiredProduct.setIsProcessed(0);
            
            if (!inventories.isEmpty()) {
                expiredProduct.setInventoryId(inventories.get(0).getId());
                expiredProduct.setWarehouseId(inventories.get(0).getWarehouseId());
            }
            
            expiredProductRepository.save(expiredProduct);
        }
    }
    
    @Override
    @Transactional
    public void autoOffShelfExpiredProducts() {
        List<ExpiredProduct> unhandled = findUnhandledExpiredProducts();
        
        for (ExpiredProduct expired : unhandled) {
            List<Inventory> inventories = inventoryRepository.findByBatchId(expired.getBatchId());
            
            for (Inventory inventory : inventories) {
                Integer qty = inventory.getQuantity();
                if (qty != null && qty > 0) {
                    inventory.setStatus(0);
                    inventoryRepository.save(inventory);
                }
            }
        }
    }
    
    @Override
    @Transactional
    public ExpiredProduct processExpiredProduct(Long id, Integer processedQuantity) {
        Optional<ExpiredProduct> expiredOpt = expiredProductRepository.findById(id);
        if (!expiredOpt.isPresent()) {
            throw new RuntimeException("过期商品不存在");
        }
        
        ExpiredProduct expired = expiredOpt.get();
        
        int processQty = processedQuantity != null ? processedQuantity : 0;
        int remainingQty = expired.getRemainingQuantity() != null ? expired.getRemainingQuantity() : 0;
        int processedQty = expired.getProcessedQuantity() != null ? expired.getProcessedQuantity() : 0;
        
        if (processQty > remainingQty) {
            throw new RuntimeException("处理数量不能超过剩余数量");
        }
        
        expired.setProcessedQuantity(processedQty + processQty);
        int newRemaining = remainingQty - processQty;
        expired.setRemainingQuantity(newRemaining);
        
        if (newRemaining <= 0) {
            expired.setIsProcessed(1);
            expired.setStatus(0);
        }
        
        return expiredProductRepository.save(expired);
    }
    
    @Override
    public List<ExpiredProduct> searchExpiredProducts(String keyword, LocalDate startDate, LocalDate endDate, Integer isProcessed) {
        List<ExpiredProduct> result = new ArrayList<>();
        
        if (isProcessed != null) {
            result = expiredProductRepository.findByIsProcessed(isProcessed);
        } else if (startDate != null && endDate != null) {
            result = expiredProductRepository.findByExpiredDateBetween(startDate, endDate);
        } else {
            result = expiredProductRepository.findAll();
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            final String kw = keyword.toLowerCase();
            result = result.stream()
                .filter(p -> 
                    (p.getProductName() != null && p.getProductName().toLowerCase().contains(kw)) ||
                    (p.getBatchNo() != null && p.getBatchNo().toLowerCase().contains(kw)) ||
                    (p.getSupplier() != null && p.getSupplier().toLowerCase().contains(kw))
                )
                .collect(java.util.stream.Collectors.toList());
        }
        
        return result;
    }
    
    @Override
    public Long countUnhandledExpiredProducts() {
        return expiredProductRepository.countUnhandledExpiredProducts();
    }
    
    @Override
    public Integer sumRemainingQuantityUnhandled() {
        Integer sum = expiredProductRepository.sumRemainingQuantityUnhandled();
        return sum != null ? sum : 0;
    }
    
    @Override
    public BigDecimal getTotalLossByDateRange(LocalDate startDate, LocalDate endDate) {
        BigDecimal total = expiredProductRepository.sumTotalCostByDateRange(startDate, endDate);
        return total != null ? total : BigDecimal.ZERO;
    }
}
