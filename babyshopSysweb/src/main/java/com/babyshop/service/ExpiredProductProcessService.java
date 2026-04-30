package com.babyshop.service;

import com.babyshop.entity.ExpiredProductProcess;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface ExpiredProductProcessService {
    
    public static final int PROCESS_TYPE_RETURN_TO_SUPPLIER = 1;
    public static final int PROCESS_TYPE_DESTROY = 2;
    public static final int PROCESS_TYPE_INTERNAL_USE = 3;
    public static final int PROCESS_TYPE_DONATION = 4;
    public static final int PROCESS_TYPE_OTHER = 5;
    
    public static final String[] PROCESS_TYPE_NAMES = {
        "",
        "退回供应商",
        "销毁",
        "内部消耗",
        "捐赠",
        "其他"
    };
    
    Optional<ExpiredProductProcess> findById(Long id);
    
    Optional<ExpiredProductProcess> findByProcessNo(String processNo);
    
    List<ExpiredProductProcess> findAll();
    
    List<ExpiredProductProcess> findByExpiredProductId(Long expiredProductId);
    
    List<ExpiredProductProcess> findByBatchId(Long batchId);
    
    List<ExpiredProductProcess> findByProcessType(Integer processType);
    
    List<ExpiredProductProcess> findByProcessDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<ExpiredProductProcess> findByImportBatchNo(String importBatchNo);
    
    ExpiredProductProcess save(ExpiredProductProcess process);
    
    void deleteById(Long id);
    
    ExpiredProductProcess createProcess(ExpiredProductProcess process, Long operatorId, String operatorName);
    
    List<ExpiredProductProcess> importProcesses(List<ExpiredProductProcess> processes, String importBatchNo, Long operatorId, String operatorName);
    
    String generateProcessNo();
    
    String generateImportBatchNo();
    
    List<ExpiredProductProcess> searchProcesses(String keyword, LocalDate startDate, LocalDate endDate, Integer processType);
    
    Map<String, Object> getStatistics(LocalDate startDate, LocalDate endDate);
    
    List<Map<String, Object>> getProcessTypeStatistics(LocalDate startDate, LocalDate endDate);
    
    List<Map<String, Object>> getSupplierStatistics(LocalDate startDate, LocalDate endDate);
    
    List<String> findAllImportBatchNos();
}
