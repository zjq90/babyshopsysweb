package com.babyshop.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/cashier")
    public String cashier() {
        return "cashier/index";
    }

    @GetMapping("/member/list")
    public String memberList() {
        return "member/list";
    }

    @GetMapping("/baby/list")
    public String babyList() {
        return "baby/list";
    }

    @GetMapping("/level/list")
    public String levelList() {
        return "level/list";
    }

    @GetMapping("/recharge/list")
    public String rechargeList() {
        return "recharge/list";
    }

    @GetMapping("/coupon/list")
    public String couponList() {
        return "coupon/list";
    }

    @GetMapping("/point/list")
    public String pointList() {
        return "point/list";
    }

    @GetMapping("/product/list")
    public String productList() {
        return "product/list";
    }

    @GetMapping("/product/category/list")
    public String productCategoryList() {
        return "product/category";
    }

    @GetMapping("/order/list")
    public String orderList() {
        return "order/list";
    }

    @GetMapping("/care/list")
    public String careList() {
        return "care/list";
    }

    @GetMapping("/parenting/list")
    public String parentingList() {
        return "parenting/list";
    }

    @GetMapping("/config/list")
    public String configList() {
        return "config/list";
    }

    @GetMapping("/hardware/list")
    public String hardwareList() {
        return "hardware/list";
    }
}
