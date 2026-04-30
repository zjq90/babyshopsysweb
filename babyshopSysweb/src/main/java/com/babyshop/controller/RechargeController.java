package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.RechargeRecord;
import com.babyshop.service.RechargeRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/recharge")
@RequiredArgsConstructor
public class RechargeController {

    private final RechargeRecordService rechargeRecordService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "储值管理");
        model.addAttribute("activeMenu", "recharge");
        return "recharge/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "会员充值");
        model.addAttribute("activeMenu", "recharge");
        return "recharge/form";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<RechargeRecord> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Long memberId,
            String keyword,
            Integer type,
            Integer status) {
        return rechargeRecordService.getPage(pageNum, pageSize, memberId, keyword, type, status);
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<RechargeRecord> detail(@PathVariable Long id) {
        RechargeRecord record = rechargeRecordService.getDetail(id);
        return Result.success(record);
    }

    @GetMapping("/member/{memberId}")
    @ResponseBody
    public List<RechargeRecord> getByMemberId(@PathVariable Long memberId) {
        return rechargeRecordService.getByMemberId(memberId);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<RechargeRecord> add(@RequestBody RechargeRecord record) {
        return rechargeRecordService.addRecharge(record);
    }

    @PostMapping("/status/update")
    @ResponseBody
    public Result<?> updateStatus(Long id, Integer status) {
        return rechargeRecordService.updateStatus(id, status);
    }
}
