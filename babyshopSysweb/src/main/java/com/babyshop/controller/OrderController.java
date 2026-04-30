package com.babyshop.controller;

import com.babyshop.common.PageResult;
import com.babyshop.common.Result;
import com.babyshop.entity.OrderInfo;
import com.babyshop.service.OrderInfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderInfoService orderInfoService;

    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("pageTitle", "订单管理");
        model.addAttribute("activeMenu", "order");
        return "order/list";
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        OrderInfo order = orderInfoService.getDetail(id);
        model.addAttribute("order", order);
        model.addAttribute("pageTitle", "订单详情");
        model.addAttribute("activeMenu", "order");
        return "order/detail";
    }

    @GetMapping("/page")
    @ResponseBody
    public PageResult<OrderInfo> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            Long memberId,
            String keyword,
            Integer status) {
        return orderInfoService.getPage(pageNum, pageSize, memberId, keyword, status);
    }

    @GetMapping("/info/{id}")
    @ResponseBody
    public Result<OrderInfo> info(@PathVariable Long id) {
        OrderInfo order = orderInfoService.getDetail(id);
        return Result.success(order);
    }

    @GetMapping("/orderNo/{orderNo}")
    @ResponseBody
    public Result<OrderInfo> getByOrderNo(@PathVariable String orderNo) {
        OrderInfo order = orderInfoService.getByOrderNo(orderNo);
        return Result.success(order);
    }

    @GetMapping("/member/{memberId}")
    @ResponseBody
    public List<OrderInfo> getByMemberId(@PathVariable Long memberId) {
        return orderInfoService.getByMemberId(memberId);
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<OrderInfo> add(@RequestBody OrderInfo order) {
        return orderInfoService.addOrder(order);
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<OrderInfo> update(@RequestBody OrderInfo order) {
        return orderInfoService.updateOrder(order);
    }

    @PostMapping("/status/update")
    @ResponseBody
    public Result<?> updateStatus(Long id, Integer status) {
        return orderInfoService.updateStatus(id, status);
    }
}
