package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.ParentingKnowledge;
import com.babyshop.service.ParentingKnowledgeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/parenting")
@RequiredArgsConstructor
public class ParentingKnowledgeController {

    private final ParentingKnowledgeService parentingKnowledgeService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "育儿知识");
        model.addAttribute("activeMenu", "parenting");
        return "parenting/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "添加育儿知识");
        model.addAttribute("activeMenu", "parenting");
        return "parenting/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        ParentingKnowledge knowledge = parentingKnowledgeService.getDetail(id);
        model.addAttribute("knowledge", knowledge);
        model.addAttribute("pageTitle", "编辑育儿知识");
        model.addAttribute("activeMenu", "parenting");
        return "parenting/form";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        ParentingKnowledge knowledge = parentingKnowledgeService.getDetail(id);
        model.addAttribute("knowledge", knowledge);
        model.addAttribute("pageTitle", "育儿知识详情");
        model.addAttribute("activeMenu", "parenting");
        return "parenting/detail";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<ParentingKnowledge> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            String keyword,
            String category,
            Integer status) {
        return parentingKnowledgeService.getPage(pageNum, pageSize, keyword, category, status);
    }

    @GetMapping("/info/{id}")
    @ResponseBody
    public Result<ParentingKnowledge> info(@PathVariable Long id) {
        ParentingKnowledge knowledge = parentingKnowledgeService.getDetail(id);
        return Result.success(knowledge);
    }

    @GetMapping("/age/{startAge}/{endAge}")
    @ResponseBody
    public List<ParentingKnowledge> getByAgeRange(@PathVariable Integer startAge, @PathVariable Integer endAge) {
        return parentingKnowledgeService.getByAgeRange(startAge, endAge);
    }

    @GetMapping("/hot")
    @ResponseBody
    public List<ParentingKnowledge> getHotKnowledge() {
        return parentingKnowledgeService.getHotKnowledge();
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<ParentingKnowledge> add(@RequestBody ParentingKnowledge knowledge) {
        return parentingKnowledgeService.addKnowledge(knowledge);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<ParentingKnowledge> update(@RequestBody ParentingKnowledge knowledge) {
        return parentingKnowledgeService.updateKnowledge(knowledge);
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestBody List<Long> ids) {
        return parentingKnowledgeService.deleteKnowledge(ids);
    }
}
