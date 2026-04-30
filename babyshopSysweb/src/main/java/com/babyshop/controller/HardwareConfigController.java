package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.HardwareConfig;
import com.babyshop.service.HardwareConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/hardware")
@RequiredArgsConstructor
public class HardwareConfigController {

    private final HardwareConfigService hardwareConfigService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "硬件配置");
        model.addAttribute("activeMenu", "hardware");
        model.addAttribute("configs", hardwareConfigService.getAllConfigs());
        return "hardware/list";
    }

    @GetMapping("/all")
    @ResponseBody
    public List<HardwareConfig> getAll() {
        return hardwareConfigService.getAllConfigs();
    }

    @GetMapping("/type/{hardwareType}")
    @ResponseBody
    public Result<HardwareConfig> getByType(@PathVariable String hardwareType) {
        HardwareConfig config = hardwareConfigService.getByType(hardwareType);
        return Result.success(config);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<HardwareConfig> add(@RequestBody HardwareConfig config) {
        return hardwareConfigService.addConfig(config);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<HardwareConfig> update(@RequestBody HardwareConfig config) {
        return hardwareConfigService.updateConfig(config);
    }

    @PostMapping("/save")
    @ResponseBody
    public Result<HardwareConfig> save(@RequestBody HardwareConfig config) {
        if (config.getId() != null) {
            return hardwareConfigService.updateConfig(config);
        } else {
            return hardwareConfigService.addConfig(config);
        }
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Long id) {
        return hardwareConfigService.deleteConfig(id);
    }
}
