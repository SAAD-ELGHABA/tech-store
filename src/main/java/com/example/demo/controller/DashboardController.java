package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.demo.service.DashboardService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class DashboardController {
    
    private final DashboardService dashboardService;
    
    @GetMapping("/dashboard/admin")
    public String index(Model model){
        model.addAttribute("usersCount",dashboardService.getStaticsCounts().getUsersCount());
        model.addAttribute("productsCount",dashboardService.getStaticsCounts().getProductsCount());
        model.addAttribute("ordersCount",dashboardService.getStaticsCounts().getOrdersCount());
        model.addAttribute("revenue",dashboardService.getStaticsCounts().getRevenue());
        model.addAttribute("recentOrders", dashboardService.getLast10Orders());
        model.addAttribute("ordersPerDay",dashboardService.getLast7DaysOrders());
        return "dashboard/index";
    }

}
