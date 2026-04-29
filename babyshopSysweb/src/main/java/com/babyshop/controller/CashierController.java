package com.babyshop.controller;

import com.babyshop.common.Result;
import com.babyshop.entity.*;
import com.babyshop.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Controller
@RequestMapping("/cashier")
public class CashierController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private MemberService memberService;
    
    @Autowired
    private SystemConfigService configService;
    
    @GetMapping("")
    public String cashier(Model model) {
        return "cashier/index";
    }
    
    @PostMapping("/api/scan")
    @ResponseBody
    public Result<Object> scan(@RequestParam String code) {
        Object result = productService.searchByBarcodeOrCode(code);
        if (result == null) {
            return Result.error("未找到商品");
        }
        return Result.success(result);
    }
    
    @PostMapping("/api/member/search")
    @ResponseBody
    public Result<Member> searchMember(@RequestParam String keyword) {
        Optional<Member> memberOpt;
        
        memberOpt = memberService.findByPhone(keyword);
        if (memberOpt.isPresent()) {
            return Result.success(memberOpt.get());
        }
        
        memberOpt = memberService.findByMemberNo(keyword);
        return memberOpt.map(Result::success).orElseGet(() -> Result.error("未找到会员"));
    }
    
    @PostMapping("/api/order/create")
    @ResponseBody
    public Result<Order> createOrder(@RequestBody Map<String, Object> request) {
        try {
            Order order = new Order();
            
            if (request.containsKey("memberId")) {
                order.setMemberId(Long.parseLong(request.get("memberId").toString()));
            }
            if (request.containsKey("cashierName")) {
                order.setCashierName(request.get("cashierName").toString());
            }
            if (request.containsKey("remark")) {
                order.setRemark(request.get("remark").toString());
            }
            
            order.setTotalAmount(BigDecimal.ZERO);
            order.setDiscountAmount(BigDecimal.ZERO);
            order.setPayAmount(BigDecimal.ZERO);
            order.setOrderStatus(0);
            order.setIsSuspended(0);
            
            List<OrderItem> items = new ArrayList<>();
            if (request.containsKey("items")) {
                List<Map<String, Object>> itemList = (List<Map<String, Object>>) request.get("items");
                for (Map<String, Object> itemData : itemList) {
                    OrderItem item = new OrderItem();
                    item.setProductId(Long.parseLong(itemData.get("productId").toString()));
                    item.setProductSkuId(Long.parseLong(itemData.get("productSkuId").toString()));
                    item.setProductName(itemData.get("productName").toString());
                    item.setQuantity(Integer.parseInt(itemData.get("quantity").toString()));
                    item.setUnitPrice(new BigDecimal(itemData.get("unitPrice").toString()));
                    item.setTotalPrice(new BigDecimal(itemData.get("totalPrice").toString()));
                    
                    if (itemData.containsKey("skuSpec")) {
                        item.setSkuSpec(itemData.get("skuSpec").toString());
                    }
                    if (itemData.containsKey("barcode")) {
                        item.setBarcode(itemData.get("barcode").toString());
                    }
                    
                    items.add(item);
                }
            }
            
            Order savedOrder = orderService.createOrder(order, items);
            return Result.success("订单创建成功", savedOrder);
            
        } catch (Exception e) {
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/order/pay")
    @ResponseBody
    public Result<Order> payOrder(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = Long.parseLong(request.get("orderId").toString());
            Integer paymentMethod = Integer.parseInt(request.get("paymentMethod").toString());
            
            Map<String, Object> paymentParams = new HashMap<>();
            if (request.containsKey("transactionId")) {
                paymentParams.put("transactionId", request.get("transactionId"));
            }
            
            if (request.containsKey("memberId") && request.containsKey("pointsUsed")) {
                Long memberId = Long.parseLong(request.get("memberId").toString());
                Integer pointsUsed = Integer.parseInt(request.get("pointsUsed").toString());
                if (pointsUsed > 0) {
                    memberService.deductPoints(memberId, pointsUsed);
                }
            }
            
            Order order = orderService.payOrder(orderId, paymentMethod, paymentParams);
            return Result.success("支付成功", order);
            
        } catch (Exception e) {
            return Result.error("支付失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/order/suspend")
    @ResponseBody
    public Result<Order> suspendOrder(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = Long.parseLong(request.get("orderId").toString());
            String reason = request.containsKey("reason") ? request.get("reason").toString() : "";
            
            Order order = orderService.suspendOrder(orderId, reason);
            return Result.success("订单已挂起", order);
            
        } catch (Exception e) {
            return Result.error("挂起失败：" + e.getMessage());
        }
    }
    
    @PostMapping("/api/order/resume")
    @ResponseBody
    public Result<Order> resumeOrder(@RequestBody Map<String, Object> request) {
        try {
            Long orderId = Long.parseLong(request.get("orderId").toString());
            
            Order order = orderService.resumeOrder(orderId);
            return Result.success("订单已恢复", order);
            
        } catch (Exception e) {
            return Result.error("恢复失败：" + e.getMessage());
        }
    }
    
    @GetMapping("/api/suspended")
    @ResponseBody
    public Result<List<Order>> getSuspendedOrders() {
        List<Order> orders = orderService.findByIsSuspended(1);
        return Result.success(orders);
    }
    
    @GetMapping("/api/order/{orderId}")
    @ResponseBody
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long orderId) {
        Optional<Order> orderOpt = orderService.findById(orderId);
        if (!orderOpt.isPresent()) {
            return Result.error("订单不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("order", orderOpt.get());
        result.put("items", orderService.getOrderItemsByOrderId(orderId));
        
        return Result.success(result);
    }
    
    @GetMapping("/api/payment-methods")
    @ResponseBody
    public Result<List<Map<String, Object>>> getPaymentMethods() {
        List<Map<String, Object>> methods = new ArrayList<>();
        
        if (configService.getConfigValueAsBoolean("payment.cash.enabled", true)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", 1);
            m.put("name", "现金支付");
            m.put("enabled", true);
            methods.add(m);
        }
        if (configService.getConfigValueAsBoolean("payment.wechat.enabled", true)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", 2);
            m.put("name", "微信支付");
            m.put("enabled", true);
            methods.add(m);
        }
        if (configService.getConfigValueAsBoolean("payment.alipay.enabled", true)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", 3);
            m.put("name", "支付宝");
            m.put("enabled", true);
            methods.add(m);
        }
        if (configService.getConfigValueAsBoolean("payment.member.enabled", true)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", 4);
            m.put("name", "储值卡");
            m.put("enabled", true);
            methods.add(m);
        }
        if (configService.getConfigValueAsBoolean("payment.points.enabled", true)) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", 5);
            m.put("name", "积分抵扣");
            m.put("enabled", true);
            methods.add(m);
        }
        
        return Result.success(methods);
    }
}
