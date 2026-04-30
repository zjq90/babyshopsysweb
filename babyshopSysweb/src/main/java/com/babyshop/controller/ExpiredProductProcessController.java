package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.ExpiredProductProcess;
import com.babyshop.service.ExpiredProductProcessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;

@Controller
@RequestMapping("/expired-process")
public class ExpiredProductProcessController {
    
    @Autowired
    private ExpiredProductProcessService processService;
    
    @GetMapping("")
    public String list(Model model) {
        return "expired-process/index";
    }
    
    @GetMapping("/import")
    public String importPage(Model model) {
        return "expired-process/import";
    }
    
    @GetMapping("/statistics")
    public String statisticsPage(Model model) {
        return "expired-process/statistics";
    }
    
    @GetMapping("/api/list")
    @ResponseBody
    public Result<List<ExpiredProductProcess>> getList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(required = false) Integer processType) {
        
        List<ExpiredProductProcess> list = processService.searchProcesses(keyword, startDate, endDate, processType);
        return Result.success(list);
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public Result<ExpiredProductProcess> getById(@PathVariable Long id) {
        Optional<ExpiredProductProcess> opt = processService.findById(id);
        return opt.map(Result::success).orElseGet(() -> Result.error("数据不存在"));
    }
    
    @GetMapping("/api/by-process-no/{processNo}")
    @ResponseBody
    public Result<ExpiredProductProcess> getByProcessNo(@PathVariable String processNo) {
        Optional<ExpiredProductProcess> opt = processService.findByProcessNo(processNo);
        return opt.map(Result::success).orElseGet(() -> Result.error("数据不存在"));
    }
    
    @GetMapping("/api/by-import-batch/{importBatchNo}")
    @ResponseBody
    public Result<List<ExpiredProductProcess>> getByImportBatchNo(@PathVariable String importBatchNo) {
        List<ExpiredProductProcess> list = processService.findByImportBatchNo(importBatchNo);
        return Result.success(list);
    }
    
    @PostMapping("/api/create")
    @ResponseBody
    public Result<ExpiredProductProcess> createProcess(@RequestBody ExpiredProductProcess process) {
        try {
            ExpiredProductProcess saved = processService.createProcess(process, 1L, "管理员");
            return Result.success("创建成功", saved);
        } catch (Exception e) {
            return Result.error("创建失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/import")
    @ResponseBody
    public Result<List<ExpiredProductProcess>> importProcesses(@RequestBody List<ExpiredProductProcess> processes) {
        try {
            String importBatchNo = processService.generateImportBatchNo();
            List<ExpiredProductProcess> savedList = processService.importProcesses(processes, importBatchNo, 1L, "管理员");
            return Result.success("导入成功，共" + savedList.size() + "条记录", savedList);
        } catch (Exception e) {
            return Result.error("导入失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Long id) {
        try {
            processService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/api/stats")
    @ResponseBody
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        Map<String, Object> stats = processService.getStatistics(startDate, endDate);
        stats.put("startDate", startDate);
        stats.put("endDate", endDate);
        
        return Result.success(stats);
    }
    
    @GetMapping("/api/by-type")
    @ResponseBody
    public Result<List<Map<String, Object>>> getProcessTypeStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        List<Map<String, Object>> list = processService.getProcessTypeStatistics(startDate, endDate);
        return Result.success(list);
    }
    
    @GetMapping("/api/by-supplier")
    @ResponseBody
    public Result<List<Map<String, Object>>> getSupplierStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        List<Map<String, Object>> list = processService.getSupplierStatistics(startDate, endDate);
        return Result.success(list);
    }
    
    @GetMapping("/api/import-batches")
    @ResponseBody
    public Result<List<String>> getImportBatchNos() {
        List<String> list = processService.findAllImportBatchNos();
        return Result.success(list);
    }
    
    @GetMapping("/api/process-types")
    @ResponseBody
    public Result<List<Map<String, Object>>> getProcessTypes() {
        List<Map<String, Object>> types = new ArrayList<>();
        
        for (int i = 1; i < ExpiredProductProcessService.PROCESS_TYPE_NAMES.length; i++) {
            Map<String, Object> item = new HashMap<>();
            item.put("code", i);
            item.put("name", ExpiredProductProcessService.PROCESS_TYPE_NAMES[i]);
            types.add(item);
        }
        
        return Result.success(types);
    }
}
