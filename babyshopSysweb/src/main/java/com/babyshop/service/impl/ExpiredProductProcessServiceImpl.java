package com.babyshop.service.impl;

import com.babyshop.entity.ExpiredProduct;
import com.babyshop.entity.ExpiredProductProcess;
import com.babyshop.repository.ExpiredProductProcessRepository;
import com.babyshop.repository.ExpiredProductRepository;
import com.babyshop.service.ExpiredProductProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ExpiredProductProcessServiceImpl implements ExpiredProductProcessService {
    
    @Autowired
    private ExpiredProductProcessRepository processRepository;
    
    @Autowired
    private ExpiredProductRepository expiredProductRepository;
    
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
    private final Random random = new Random();
    
    @Override
    public Optional<ExpiredProductProcess> findById(Long id) {
        return processRepository.findById(id);
    }
    
    @Override
    public Optional<ExpiredProductProcess> findByProcessNo(String processNo) {
        return processRepository.findByProcessNo(processNo);
    }
    
    @Override
    public List<ExpiredProductProcess> findAll() {
        return processRepository.findAll();
    }
    
    @Override
    public List<ExpiredProductProcess> findByExpiredProductId(Long expiredProductId) {
        return processRepository.findByExpiredProductId(expiredProductId);
    }
    
    @Override
    public List<ExpiredProductProcess> findByBatchId(Long batchId) {
        return processRepository.findByBatchId(batchId);
    }
    
    @Override
    public List<ExpiredProductProcess> findByProcessType(Integer processType) {
        return processRepository.findByProcessType(processType);
    }
    
    @Override
    public List<ExpiredProductProcess> findByProcessDateBetween(LocalDate startDate, LocalDate endDate) {
        return processRepository.findByProcessDateBetween(startDate, endDate);
    }
    
    @Override
    public List<ExpiredProductProcess> findByImportBatchNo(String importBatchNo) {
        return processRepository.findByImportBatchNo(importBatchNo);
    }
    
    @Override
    public ExpiredProductProcess save(ExpiredProductProcess process) {
        return processRepository.save(process);
    }
    
    @Override
    public void deleteById(Long id) {
        processRepository.deleteById(id);
    }
    
    @Override
    @Transactional
    public ExpiredProductProcess createProcess(ExpiredProductProcess process, Long operatorId, String operatorName) {
        if (process.getProcessNo() == null || process.getProcessNo().isEmpty()) {
            process.setProcessNo(generateProcessNo());
        }
        
        process.setOperatorId(operatorId);
        process.setOperatorName(operatorName);
        process.setProcessDate(LocalDate.now());
        process.setStatus(1);
        process.setIsImported(0);
        
        if (process.getProcessType() != null && process.getProcessType() > 0 && process.getProcessType() < PROCESS_TYPE_NAMES.length) {
            process.setProcessTypeName(PROCESS_TYPE_NAMES[process.getProcessType()]);
        }
        
        if (process.getCostPrice() != null && process.getQuantity() != null) {
            process.setTotalCost(process.getCostPrice().multiply(BigDecimal.valueOf(process.getQuantity())));
        }
        
        ExpiredProductProcess saved = processRepository.save(process);
        
        if (process.getExpiredProductId() != null && process.getQuantity() != null) {
            Optional<ExpiredProduct> expiredOpt = expiredProductRepository.findById(process.getExpiredProductId());
            if (expiredOpt.isPresent()) {
                ExpiredProduct expired = expiredOpt.get();
                int processedQty = expired.getProcessedQuantity() != null ? expired.getProcessedQuantity() : 0;
                int remainingQty = expired.getRemainingQuantity() != null ? expired.getRemainingQuantity() : 0;
                int processQty = process.getQuantity();
                
                expired.setProcessedQuantity(processedQty + processQty);
                expired.setRemainingQuantity(remainingQty - processQty);
                
                int newRemaining = remainingQty - processQty;
                if (newRemaining <= 0) {
                    expired.setIsProcessed(1);
                    expired.setStatus(0);
                }
                
                expiredProductRepository.save(expired);
            }
        }
        
        return saved;
    }
    
    @Override
    @Transactional
    public List<ExpiredProductProcess> importProcesses(List<ExpiredProductProcess> processes, String importBatchNo, Long operatorId, String operatorName) {
        String actualImportBatchNo = importBatchNo != null ? importBatchNo : generateImportBatchNo();
        LocalDate processDate = LocalDate.now();
        
        List<ExpiredProductProcess> savedList = new ArrayList<>();
        
        for (ExpiredProductProcess process : processes) {
            process.setProcessNo(generateProcessNo());
            process.setOperatorId(operatorId);
            process.setOperatorName(operatorName);
            process.setProcessDate(processDate);
            process.setStatus(1);
            process.setIsImported(1);
            process.setImportBatchNo(actualImportBatchNo);
            
            if (process.getProcessType() != null && process.getProcessType() > 0 && process.getProcessType() < PROCESS_TYPE_NAMES.length) {
                process.setProcessTypeName(PROCESS_TYPE_NAMES[process.getProcessType()]);
            }
            
            if (process.getCostPrice() != null && process.getQuantity() != null) {
                process.setTotalCost(process.getCostPrice().multiply(BigDecimal.valueOf(process.getQuantity())));
            }
            
            ExpiredProductProcess saved = processRepository.save(process);
            savedList.add(saved);
            
            if (process.getExpiredProductId() != null && process.getQuantity() != null) {
                Optional<ExpiredProduct> expiredOpt = expiredProductRepository.findById(process.getExpiredProductId());
                if (expiredOpt.isPresent()) {
                    ExpiredProduct expired = expiredOpt.get();
                    int processedQty = expired.getProcessedQuantity() != null ? expired.getProcessedQuantity() : 0;
                    int remainingQty = expired.getRemainingQuantity() != null ? expired.getRemainingQuantity() : 0;
                    int processQty = process.getQuantity();
                    
                    expired.setProcessedQuantity(processedQty + processQty);
                    expired.setRemainingQuantity(remainingQty - processQty);
                    
                    int newRemaining = remainingQty - processQty;
                    if (newRemaining <= 0) {
                        expired.setIsProcessed(1);
                        expired.setStatus(0);
                    }
                    
                    expiredProductRepository.save(expired);
                }
            }
        }
        
        return savedList;
    }
    
    @Override
    public String generateProcessNo() {
        String dateStr = LocalDateTime.now().format(dateFormatter);
        String randomStr = String.format("%06d", random.nextInt(1000000));
        return "EP" + dateStr + randomStr;
    }
    
    @Override
    public String generateImportBatchNo() {
        String dateStr = LocalDateTime.now().format(dateFormatter);
        String randomStr = String.format("%04d", random.nextInt(10000));
        return "IMP" + dateStr + randomStr;
    }
    
    @Override
    public List<ExpiredProductProcess> searchProcesses(String keyword, LocalDate startDate, LocalDate endDate, Integer processType) {
        List<ExpiredProductProcess> result = new ArrayList<>();
        
        if (startDate != null && endDate != null) {
            result = processRepository.findByDateRange(startDate, endDate);
        } else if (processType != null) {
            result = processRepository.findByProcessType(processType);
        } else {
            result = processRepository.findAll();
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            final String kw = keyword.toLowerCase();
            result = result.stream()
                .filter(p -> 
                    (p.getProductName() != null && p.getProductName().toLowerCase().contains(kw)) ||
                    (p.getBatchNo() != null && p.getBatchNo().toLowerCase().contains(kw)) ||
                    (p.getProcessNo() != null && p.getProcessNo().toLowerCase().contains(kw)) ||
                    (p.getSupplier() != null && p.getSupplier().toLowerCase().contains(kw)) ||
                    (p.getImportBatchNo() != null && p.getImportBatchNo().toLowerCase().contains(kw))
                )
                .collect(java.util.stream.Collectors.toList());
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> stats = new HashMap<>();
        
        List<ExpiredProductProcess> processes = processRepository.findByDateRange(startDate, endDate);
        
        int totalQuantity = processes.stream()
            .mapToInt(p -> p.getQuantity() != null ? p.getQuantity() : 0)
            .sum();
        
        BigDecimal totalCost = processes.stream()
            .map(p -> p.getTotalCost() != null ? p.getTotalCost() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalRefund = processes.stream()
            .map(p -> p.getRefundAmount() != null ? p.getRefundAmount() : BigDecimal.ZERO)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        long returnCount = processes.stream()
            .filter(p -> p.getProcessType() != null && PROCESS_TYPE_RETURN_TO_SUPPLIER == p.getProcessType())
            .count();
        
        long destroyCount = processes.stream()
            .filter(p -> p.getProcessType() != null && PROCESS_TYPE_DESTROY == p.getProcessType())
            .count();
        
        stats.put("totalQuantity", totalQuantity);
        stats.put("totalCost", totalCost);
        stats.put("totalRefund", totalRefund);
        stats.put("returnCount", returnCount);
        stats.put("destroyCount", destroyCount);
        stats.put("totalCount", processes.size());
        
        return stats;
    }
    
    @Override
    public List<Map<String, Object>> getProcessTypeStatistics(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (int i = 1; i < PROCESS_TYPE_NAMES.length; i++) {
            Integer quantity = processRepository.sumQuantityByProcessTypeAndDateRange(i, startDate, endDate);
            BigDecimal totalCost = processRepository.sumTotalCostByProcessTypeAndDateRange(i, startDate, endDate);
            BigDecimal refundAmount = processRepository.sumRefundAmountByProcessTypeAndDateRange(i, startDate, endDate);
            
            Map<String, Object> item = new HashMap<>();
            item.put("processType", i);
            item.put("processTypeName", PROCESS_TYPE_NAMES[i]);
            item.put("quantity", quantity != null ? quantity : 0);
            item.put("totalCost", totalCost != null ? totalCost : BigDecimal.ZERO);
            item.put("refundAmount", refundAmount != null ? refundAmount : BigDecimal.ZERO);
            
            result.add(item);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getSupplierStatistics(LocalDate startDate, LocalDate endDate) {
        List<ExpiredProductProcess> processes = processRepository.findByDateRange(startDate, endDate);
        
        Map<String, Map<String, Object>> supplierMap = new HashMap<>();
        
        for (ExpiredProductProcess process : processes) {
            String supplier = process.getSupplier() != null ? process.getSupplier() : "未知供应商";
            
            Map<String, Object> item = supplierMap.computeIfAbsent(supplier, k -> {
                Map<String, Object> newItem = new HashMap<>();
                newItem.put("supplier", supplier);
                newItem.put("quantity", 0);
                newItem.put("totalCost", BigDecimal.ZERO);
                newItem.put("refundAmount", BigDecimal.ZERO);
                newItem.put("returnQuantity", 0);
                newItem.put("destroyQuantity", 0);
                return newItem;
            });
            
            int qty = process.getQuantity() != null ? process.getQuantity() : 0;
            
            Object qtyObj = item.get("quantity");
            int currentQty = qtyObj instanceof Integer ? (Integer) qtyObj : 0;
            item.put("quantity", currentQty + qty);
            
            BigDecimal cost = process.getTotalCost() != null ? process.getTotalCost() : BigDecimal.ZERO;
            BigDecimal currentCost = item.get("totalCost") instanceof BigDecimal ? 
                (BigDecimal) item.get("totalCost") : BigDecimal.ZERO;
            item.put("totalCost", currentCost.add(cost));
            
            BigDecimal refund = process.getRefundAmount() != null ? process.getRefundAmount() : BigDecimal.ZERO;
            BigDecimal currentRefund = item.get("refundAmount") instanceof BigDecimal ? 
                (BigDecimal) item.get("refundAmount") : BigDecimal.ZERO;
            item.put("refundAmount", currentRefund.add(refund));
            
            Integer processType = process.getProcessType();
            if (processType != null && PROCESS_TYPE_RETURN_TO_SUPPLIER == processType) {
                Object returnQtyObj = item.get("returnQuantity");
                int currentReturnQty = returnQtyObj instanceof Integer ? (Integer) returnQtyObj : 0;
                item.put("returnQuantity", currentReturnQty + qty);
            } else if (processType != null && PROCESS_TYPE_DESTROY == processType) {
                Object destroyQtyObj = item.get("destroyQuantity");
                int currentDestroyQty = destroyQtyObj instanceof Integer ? (Integer) destroyQtyObj : 0;
                item.put("destroyQuantity", currentDestroyQty + qty);
            }
        }
        
        return new ArrayList<>(supplierMap.values());
    }
    
    @Override
    public List<String> findAllImportBatchNos() {
        return processRepository.findAllImportBatchNos();
    }
}
