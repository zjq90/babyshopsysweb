package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.BabyInfo;
import com.babyshop.service.BabyInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/baby")
@RequiredArgsConstructor
public class BabyInfoController {

    private final BabyInfoService babyInfoService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "宝宝档案管理");
        model.addAttribute("activeMenu", "baby");
        return "baby/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "添加宝宝档案");
        model.addAttribute("activeMenu", "baby");
        return "baby/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        BabyInfo babyInfo = babyInfoService.getDetail(id);
        model.addAttribute("babyInfo", babyInfo);
        model.addAttribute("pageTitle", "编辑宝宝档案");
        model.addAttribute("activeMenu", "baby");
        return "baby/form";
    }

    @GetMapping("/view/{id}")
    public String view(@PathVariable Long id, Model model) {
        BabyInfo babyInfo = babyInfoService.getDetail(id);
        model.addAttribute("babyInfo", babyInfo);
        model.addAttribute("pageTitle", "查看宝宝档案");
        model.addAttribute("activeMenu", "baby");
        return "baby/view";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<BabyInfo> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Long memberId,
            String keyword,
            Integer status) {
        return babyInfoService.getPage(pageNum, pageSize, memberId, keyword, status);
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<BabyInfo> detail(@PathVariable Long id) {
        BabyInfo babyInfo = babyInfoService.getDetail(id);
        return Result.success(babyInfo);
    }

    @GetMapping("/member/{memberId}")
    @ResponseBody
    public List<BabyInfo> getByMemberId(@PathVariable Long memberId) {
        return babyInfoService.getByMemberId(memberId);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<BabyInfo> add(@RequestBody BabyInfo babyInfo) {
        return babyInfoService.addBabyInfo(babyInfo);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<BabyInfo> update(@RequestBody BabyInfo babyInfo) {
        return babyInfoService.updateBabyInfo(babyInfo);
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestBody List<Long> ids) {
        return babyInfoService.deleteBabyInfo(ids);
    }
}
