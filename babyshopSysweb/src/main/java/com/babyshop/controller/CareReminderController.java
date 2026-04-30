package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.CareReminder;
import com.babyshop.service.CareReminderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/care")
@RequiredArgsConstructor
public class CareReminderController {

    private final CareReminderService careReminderService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "关怀提醒");
        model.addAttribute("activeMenu", "care");
        return "care/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "添加提醒");
        model.addAttribute("activeMenu", "care");
        return "care/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        CareReminder reminder = careReminderService.getDetail(id);
        model.addAttribute("reminder", reminder);
        model.addAttribute("pageTitle", "编辑提醒");
        model.addAttribute("activeMenu", "care");
        return "care/form";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<CareReminder> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Long memberId,
            String keyword,
            String reminderType,
            Integer status) {
        return careReminderService.getPage(pageNum, pageSize, memberId, keyword, reminderType, status);
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<CareReminder> detail(@PathVariable Long id) {
        CareReminder reminder = careReminderService.getDetail(id);
        return Result.success(reminder);
    }

    @GetMapping("/pending")
    @ResponseBody
    public List<CareReminder> pending() {
        return careReminderService.getPendingReminders();
    }

    @GetMapping("/member/{memberId}")
    @ResponseBody
    public List<CareReminder> getByMemberId(@PathVariable Long memberId) {
        return careReminderService.getByMemberId(memberId);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<CareReminder> add(@RequestBody CareReminder reminder) {
        return careReminderService.addReminder(reminder);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<CareReminder> update(@RequestBody CareReminder reminder) {
        return careReminderService.updateReminder(reminder);
    }

    @PostMapping("/status/update")
    @ResponseBody
    public Result<?> updateStatus(Long id, Integer status) {
        return careReminderService.updateStatus(id, status);
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestBody List<Long> ids) {
        return careReminderService.deleteReminder(ids);
    }
}
