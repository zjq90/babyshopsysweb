package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.ExpiredProduct;
import com.babyshop.service.ExpiredProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/expired-product")
public class ExpiredProductController {
    
    @Autowired
    private ExpiredProductService expiredProductService;
    
    @GetMapping("")
    public String list(Model model) {
        return "expired-product/index";
    }
    
    @GetMapping("/api/list")
    @ResponseBody
    public Result<List<ExpiredProduct>> getList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) Integer isProcessed) {
        
        List<ExpiredProduct> list = expiredProductService.searchExpiredProducts(keyword, startDate, endDate, isProcessed);
        return Result.success(list);
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public Result<ExpiredProduct> getById(@PathVariable Long id) {
        Optional<ExpiredProduct> opt = expiredProductService.findById(id);
        return opt.map(Result::success).orElseGet(() -> Result.error("数据不存在"));
    }
    
    @PostMapping("/api/save")
    @ResponseBody
    public Result<ExpiredProduct> save(@RequestBody ExpiredProduct expiredProduct) {
        try {
            ExpiredProduct saved = expiredProductService.save(expiredProduct);
            return Result.success(saved);
        } catch (Exception e) {
            return Result.error("保存失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        try {
            expiredProductService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/check")
    @ResponseBody
    public Result<Void> checkAndCreateExpiredProducts() {
        try {
            expiredProductService.checkAndCreateExpiredProducts();
            return Result.success();
        } catch (Exception e) {
            return Result.error("检查失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/off-shelf")
    @ResponseBody
    public Result<Void> autoOffShelfExpiredProducts() {
        try {
            expiredProductService.autoOffShelfExpiredProducts();
            return Result.success();
        } catch (Exception e) {
            return Result.error("下架失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/process/{id}")
    @ResponseBody
    public Result<ExpiredProduct> processExpiredProduct(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> params) {
        try {
            Integer processedQuantity = params.get("processedQuantity");
            if (processedQuantity == null || processedQuantity <= 0) {
                return Result.error("处理数量不能为空");
            }
            ExpiredProduct result = expiredProductService.processExpiredProduct(id, processedQuantity);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("处理失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/api/stats")
    @ResponseBody
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        Map<String, Object> stats = new HashMap<>();
        
        Long unhandledCount = expiredProductService.countUnhandledExpiredProducts();
        Integer remainingQuantity = expiredProductService.sumRemainingQuantityUnhandled();
        
        stats.put("unhandledCount", unhandledCount);
        stats.put("remainingQuantity", remainingQuantity);
        
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        BigDecimal totalLoss = expiredProductService.getTotalLossByDateRange(startDate, endDate);
        stats.put("totalLoss", totalLoss);
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        
        return Result.success(stats);
    }
    
    @GetMapping("/api/unhandled")
    @ResponseBody
    public Result<List<ExpiredProduct>> getUnhandled() {
        List<ExpiredProduct> list = expiredProductService.findUnhandledExpiredProducts();
        return Result.success(list);
    }
    
    @GetMapping("/api/by-supplier/{supplier}")
    @ResponseBody
    public Result<List<ExpiredProduct>> getBySupplier(@PathVariable String supplier) {
        List<ExpiredProduct> list = expiredProductService.findBySupplier(supplier);
        return Result.success(list);
    }
    
    @GetMapping("/api/by-product/{productId}")
    @ResponseBody
    public Result<List<ExpiredProduct>> getByProductId(@PathVariable Long productId) {
        List<ExpiredProduct> list = expiredProductService.findByProductId(productId);
        return Result.success(list);
    }
}
