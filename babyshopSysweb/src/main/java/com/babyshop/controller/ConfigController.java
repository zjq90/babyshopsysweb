package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.SystemConfig;
import com.babyshop.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/config")
public class ConfigController {
    
    @Autowired
    private SystemConfigService configService;
    
    @GetMapping("")
    public String list(Model model) {
        List<SystemConfig> configs = configService.findAll();
        model.addAttribute("configs", configs);
        return "config/list";
    }
    
    @GetMapping("/payment")
    public String payment(Model model) {
        List<SystemConfig> paymentConfigs = configService.findByConfigCategory("payment");
        model.addAttribute("configs", paymentConfigs);
        return "config/payment";
    }
    
    @GetMapping("/hardware")
    public String hardware(Model model) {
        List<SystemConfig> hardwareConfigs = configService.findByConfigCategory("hardware");
        model.addAttribute("configs", hardwareConfigs);
        return "config/hardware";
    }
    
    @GetMapping("/system")
    public String system(Model model) {
        List<SystemConfig> systemConfigs = configService.findByConfigCategory("system");
        model.addAttribute("configs", systemConfigs);
        return "config/system";
    }
    
    @PostMapping("/api/save")
    @ResponseBody
    public Result<SystemConfig> save(@RequestBody SystemConfig config) {
        try {
            SystemConfig saved;
            if (config.getId() == null) {
                saved = configService.save(config);
            } else {
                saved = configService.updateConfigValue(config.getId(), config.getConfigValue());
            }
            return Result.success("保存成功", saved);
        } catch (Exception e) {
            return Result.error("保存失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/api/{id}")
    @ResponseBody
    public Result<SystemConfig> getById(@PathVariable Long id) {
        Optional<SystemConfig> configOpt = configService.findById(id);
        return configOpt.map(Result::success).orElseGet(() -> Result.error("配置不存在"));
    }
    
    @GetMapping("/api/category/{category}")
    @ResponseBody
    public Result<List<SystemConfig>> getByCategory(@PathVariable String category) {
        List<SystemConfig> configs = configService.findByConfigCategory(category);
        return Result.success(configs);
    }
}
