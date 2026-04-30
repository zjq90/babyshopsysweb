package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.Member;
import com.babyshop.service.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping("/list")
    public String list() {
        return "member/list";
    }

    @GetMapping("/add")
    public String add() {
        return "member/add";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        Member member = memberService.getDetail(id);
        model.addAttribute("member", member);
        return "member/edit";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Member member = memberService.getDetail(id);
        model.addAttribute("member", member);
        return "member/detail";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<Member> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            String keyword, Long levelId, Integer status) {
        return memberService.getPage(pageNum, pageSize, keyword, levelId, status);
    }

    @GetMapping("/get/{id}")
    @ResponseBody
    public Result<Member> get(@PathVariable Long id) {
        Member member = memberService.getDetail(id);
        return Result.success(member);
    }

    @GetMapping("/getByPhone")
    @ResponseBody
    public Result<Member> getByPhone(String phone) {
        return memberService.getByPhone(phone);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<Member> add(@RequestBody Member member) {
        return memberService.addMember(member);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<Member> update(@RequestBody Member member) {
        return memberService.updateMember(member);
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestBody List<Long> ids) {
        return memberService.deleteMember(ids);
    }

    @PostMapping("/updatePoints")
    @ResponseBody
    public Result<?> updatePoints(Long memberId, Integer points, String type, String description) {
        return memberService.updatePoints(memberId, points, type, description);
    }
}
