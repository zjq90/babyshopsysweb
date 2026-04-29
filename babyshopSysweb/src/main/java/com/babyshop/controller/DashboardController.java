package com.babyshop.controller;

import com.babyshop.service.ExpiryAlertService;
import com.babyshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

@Controller
public class DashboardController {
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private ExpiryAlertService alertService;
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        LocalDateTime todayStart = LocalDate.now().atStartOfDay();
        LocalDateTime todayEnd = LocalDate.now().plusDays(1).atStartOfDay();
        
        Map<String, Object> stats = orderService.getSalesStatistics(todayStart, todayEnd);
        model.addAttribute("stats", stats);
        
        int unhandledAlerts = alertService.findUnhandledAlerts().size();
        model.addAttribute("unhandledAlerts", unhandledAlerts);
        
        int criticalAlerts = alertService.findCriticalAlerts().size();
        model.addAttribute("criticalAlerts", criticalAlerts);
        
        return "dashboard";
    }
    
    @GetMapping("/")
    public String index() {
        return "redirect:/dashboard";
    }
}
