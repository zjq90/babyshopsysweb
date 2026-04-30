package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.ExpiryAlert;
import com.babyshop.entity.ProductBatch;
import com.babyshop.entity.ProductSku;
import com.babyshop.entity.Product;
import com.babyshop.repository.ProductBatchRepository;
import com.babyshop.repository.ProductSkuRepository;
import com.babyshop.repository.ProductRepository;
import com.babyshop.service.ExpiryAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/expiry-alert")
public class ExpiryAlertController {
    
    @Autowired
    private ExpiryAlertService expiryAlertService;
    
    @Autowired
    private ProductBatchRepository batchRepository;
    
    @Autowired
    private ProductSkuRepository skuRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @GetMapping("")
    public String list(Model model) {
        List<ExpiryAlert> alerts = expiryAlertService.findUnhandledAlerts();
        model.addAttribute("alerts", alerts);
        model.addAttribute("criticalAlerts", expiryAlertService.findCriticalAlerts());
        return "expiry-alert/index";
    }
    
    @GetMapping("/api/list")
    @ResponseBody
    public Result<List<Map<String, Object>>> getAlerts(
            @RequestParam(required = false) Integer isHandled,
            @RequestParam(required = false) Integer alertLevel) {
        
        List<ExpiryAlert> alerts;
        if (isHandled != null) {
            alerts = expiryAlertService.findByIsHandled(isHandled);
        } else if (alertLevel != null) {
            alerts = expiryAlertService.findByAlertLevel(alertLevel);
        } else {
            alerts = expiryAlertService.findAll();
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (ExpiryAlert alert : alerts) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", alert.getId());
            item.put("batchId", alert.getBatchId());
            item.put("productSkuId", alert.getProductSkuId());
            item.put("alertLevel", alert.getAlertLevel());
            item.put("daysRemaining", alert.getDaysRemaining());
            item.put("alertTime", alert.getAlertTime());
            item.put("isHandled", alert.getIsHandled());
            item.put("handleTime", alert.getHandleTime());
            item.put("handleNote", alert.getHandleNote());
            item.put("createTime", alert.getCreateTime());
            
            Optional<ProductBatch> batchOpt = batchRepository.findById(alert.getBatchId());
            if (batchOpt.isPresent()) {
                ProductBatch batch = batchOpt.get();
                item.put("batchNo", batch.getBatchNo());
                item.put("expiryDate", batch.getExpiryDate());
                item.put("supplier", batch.getSupplier());
                item.put("quantity", batch.getQuantity());
                
                Optional<ProductSku> skuOpt = skuRepository.findById(batch.getProductSkuId());
                if (skuOpt.isPresent()) {
                    ProductSku sku = skuOpt.get();
                    item.put("skuCode", sku.getSkuCode());
                    item.put("specText", sku.getSpecText());
                    
                    Optional<Product> productOpt = productRepository.findById(sku.getProductId());
                    if (productOpt.isPresent()) {
                        Product product = productOpt.get();
                        item.put("productName", product.getName());
                        item.put("productCode", product.getProductCode());
                    }
                }
            }
            
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        Optional<ExpiryAlert> alertOpt = expiryAlertService.findById(id);
        if (!alertOpt.isPresent()) {
            return Result.error("预警不存在");
        }
        
        ExpiryAlert alert = alertOpt.get();
        Map<String, Object> result = new HashMap<>();
        result.put("id", alert.getId());
        result.put("batchId", alert.getBatchId());
        result.put("productSkuId", alert.getProductSkuId());
        result.put("alertLevel", alert.getAlertLevel());
        result.put("daysRemaining", alert.getDaysRemaining());
        result.put("alertTime", alert.getAlertTime());
        result.put("isHandled", alert.getIsHandled());
        result.put("handleTime", alert.getHandleTime());
        result.put("handleNote", alert.getHandleNote());
        
        Optional<ProductBatch> batchOpt = batchRepository.findById(alert.getBatchId());
        if (batchOpt.isPresent()) {
            ProductBatch batch = batchOpt.get();
            result.put("batchNo", batch.getBatchNo());
            result.put("expiryDate", batch.getExpiryDate());
            result.put("supplier", batch.getSupplier());
            result.put("quantity", batch.getQuantity());
            
            Optional<ProductSku> skuOpt = skuRepository.findById(batch.getProductSkuId());
            if (skuOpt.isPresent()) {
                ProductSku sku = skuOpt.get();
                result.put("skuCode", sku.getSkuCode());
                result.put("specText", sku.getSpecText());
                
                Optional<Product> productOpt = productRepository.findById(sku.getProductId());
                if (productOpt.isPresent()) {
                    Product product = productOpt.get();
                    result.put("productName", product.getName());
                    result.put("productCode", product.getProductCode());
                }
            }
        }
        
        return Result.success(result);
    }
    
    @PostMapping("/api/check")
    @ResponseBody
    public Result<Void> checkAndGenerateAlerts() {
        try {
            expiryAlertService.checkAndGenerateAlerts();
            return Result.success();
        } catch (Exception e) {
            return Result.error("检查失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/handle/{id}")
    @ResponseBody
    public Result<ExpiryAlert> handleAlert(@PathVariable Long id, @RequestBody Map<String, String> params) {
        try {
            String note = params.get("handleNote");
            ExpiryAlert alert = expiryAlertService.handleAlert(id, note);
            return Result.success("处理成功", alert);
        } catch (Exception e) {
            return Result.error("处理失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/delete/{id}")
    @ResponseBody
    public Result<Void> deleteAlert(@PathVariable Long id) {
        try {
            expiryAlertService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/api/stats")
    @ResponseBody
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        List<ExpiryAlert> unhandled = expiryAlertService.findUnhandledAlerts();
        List<ExpiryAlert> critical = expiryAlertService.findCriticalAlerts();
        
        stats.put("unhandledCount", unhandled.size());
        stats.put("criticalCount", critical.size());
        
        int warningCount = (int) unhandled.stream()
            .filter(a -> a.getAlertLevel() != null && a.getAlertLevel() == 1)
            .count();
        stats.put("warningCount", warningCount);
        
        return Result.success(stats);
    }
    
    @GetMapping("/api/expiring")
    @ResponseBody
    public Result<List<Map<String, Object>>> getExpiringBatches(@RequestParam(defaultValue = "30") int days) {
        List<ProductBatch> batches = expiryAlertService.findExpiringBatches(days);
        List<Map<String, Object>> result = new ArrayList<>();
        
        for (ProductBatch batch : batches) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", batch.getId());
            item.put("batchNo", batch.getBatchNo());
            item.put("expiryDate", batch.getExpiryDate());
            item.put("supplier", batch.getSupplier());
            item.put("quantity", batch.getQuantity());
            
            LocalDate today = LocalDate.now();
            if (batch.getExpiryDate() != null) {
                long daysRemaining = java.time.temporal.ChronoUnit.DAYS.between(today, batch.getExpiryDate());
                item.put("daysRemaining", daysRemaining);
            }
            
            Optional<ProductSku> skuOpt = skuRepository.findById(batch.getProductSkuId());
            if (skuOpt.isPresent()) {
                ProductSku sku = skuOpt.get();
                item.put("skuCode", sku.getSkuCode());
                item.put("specText", sku.getSpecText());
                
                Optional<Product> productOpt = productRepository.findById(sku.getProductId());
                if (productOpt.isPresent()) {
                    Product product = productOpt.get();
                    item.put("productName", product.getName());
                    item.put("productCode", product.getProductCode());
                }
            }
            
            result.add(item);
        }
        
        return Result.success(result);
    }
}
