package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.SystemConfig;
import com.babyshop.service.SystemConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/config")
@RequiredArgsConstructor
public class SystemConfigController {

    private final SystemConfigService systemConfigService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "系统配置");
        model.addAttribute("activeMenu", "config");
        model.addAttribute("configs", systemConfigService.getAllConfigs());
        return "config/list";
    }

    @GetMapping("/all")
    @ResponseBody
    public List<SystemConfig> getAll() {
        return systemConfigService.getAllConfigs();
    }

    @GetMapping("/{configKey}")
    @ResponseBody
    public Result<SystemConfig> getByKey(@PathVariable String configKey) {
        SystemConfig config = systemConfigService.getByKey(configKey);
        return Result.success(config);
    }

    @GetMapping("/value/{configKey}")
    @ResponseBody
    public Result<String> getValueByKey(@PathVariable String configKey, 
                                         @RequestParam(required = false) String defaultValue) {
        String value = systemConfigService.getValueByKey(configKey, defaultValue);
        return Result.success(value);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<SystemConfig> add(@RequestBody SystemConfig config) {
        return systemConfigService.addConfig(config);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<SystemConfig> update(@RequestBody SystemConfig config) {
        return systemConfigService.updateConfig(config);
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<SystemConfig> save(@RequestBody SystemConfig config) {
        if (config.getId() != null) {
            return systemConfigService.updateConfig(config);
        } else {
            return systemConfigService.addConfig(config);
        }
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Long id) {
        return systemConfigService.deleteConfig(id);
    }
}
