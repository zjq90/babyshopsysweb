package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.MemberLevel;
import com.babyshop.service.MemberLevelService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/level")
@RequiredArgsConstructor
public class MemberLevelController {

    private final MemberLevelService memberLevelService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "会员等级管理");
        model.addAttribute("activeMenu", "level");
        model.addAttribute("levels", memberLevelService.getAllLevels());
        return "level/list";
    }

    @GetMapping("/all")
    @ResponseBody
    public List<MemberLevel> getAll() {
        return memberLevelService.getAllLevels();
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<MemberLevel> detail(@PathVariable Long id) {
        MemberLevel level = memberLevelService.getDetail(id);
        return Result.success(level);
    }

    @GetMapping("/default")
    @ResponseBody
    public Result<MemberLevel> getDefault() {
        MemberLevel level = memberLevelService.getDefaultLevel();
        return Result.success(level);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<MemberLevel> add(@RequestBody MemberLevel level) {
        return memberLevelService.addLevel(level);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<MemberLevel> update(@RequestBody MemberLevel level) {
        return memberLevelService.updateLevel(level);
    }

    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<?> delete(@PathVariable Long id) {
        return memberLevelService.deleteLevel(id);
    }
}
