package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.CouponTemplate;
import com.babyshop.service.CouponTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponTemplateService couponTemplateService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "优惠券管理");
        model.addAttribute("activeMenu", "coupon");
        return "coupon/list";
    }

    @GetMapping("/add")
    public String add(Model model) {
        model.addAttribute("pageTitle", "添加优惠券");
        model.addAttribute("activeMenu", "coupon");
        return "coupon/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        CouponTemplate coupon = couponTemplateService.getDetail(id);
        model.addAttribute("coupon", coupon);
        model.addAttribute("pageTitle", "编辑优惠券");
        model.addAttribute("activeMenu", "coupon");
        return "coupon/form";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<CouponTemplate> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            String keyword,
            Integer couponType,
            Integer status) {
        return couponTemplateService.getPage(pageNum, pageSize, keyword, couponType, status);
    }

    @GetMapping("/detail/{id}")
    @ResponseBody
    public Result<CouponTemplate> detail(@PathVariable Long id) {
        CouponTemplate coupon = couponTemplateService.getDetail(id);
        return Result.success(coupon);
    }

    @GetMapping("/available")
    @ResponseBody
    public List<CouponTemplate> available() {
        return couponTemplateService.getAvailableCoupons();
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<CouponTemplate> add(@RequestBody CouponTemplate coupon) {
        return couponTemplateService.addCoupon(coupon);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<CouponTemplate> update(@RequestBody CouponTemplate coupon) {
        return couponTemplateService.updateCoupon(coupon);
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestBody List<Long> ids) {
        return couponTemplateService.deleteCoupon(ids);
    }

    @PostMapping("/status/update")
    @ResponseBody
    public Result<?> updateStatus(Long id, Integer status) {
        return couponTemplateService.updateStatus(id, status);
    }
}
