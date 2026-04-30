package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.PointRecord;
import com.babyshop.service.PointRecordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/point")
@RequiredArgsConstructor
public class PointController {

    private final PointRecordService pointRecordService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "积分管理");
        model.addAttribute("activeMenu", "point");
        return "point/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "积分操作");
        model.addAttribute("activeMenu", "point");
        return "point/form";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<PointRecord> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Long memberId,
            String keyword,
            Integer type) {
        return pointRecordService.getPage(pageNum, pageSize, memberId, keyword, type);
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<PointRecord> detail(@PathVariable Long id) {
        PointRecord record = pointRecordService.getDetail(id);
        return Result.success(record);
    }

    @GetMapping("/member/{memberId}")
    @ResponseBody
    public List<PointRecord> getByMemberId(@PathVariable Long memberId) {
        return pointRecordService.getByMemberId(memberId);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<PointRecord> add(@RequestBody PointRecord record) {
        return pointRecordService.addPointRecord(record);
    }
}
