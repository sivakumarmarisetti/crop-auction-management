package com.cropmanagement.controller;

import com.cropmanagement.dto.AdminDashboardResponse;
import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.BuyerDashboardResponse;
import com.cropmanagement.dto.FarmerDashboardResponse;
import com.cropmanagement.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Admin Dashboard
     */
    @GetMapping("/admin")
    public ApiResponse<AdminDashboardResponse> adminDashboard() {
        return dashboardService.getAdminDashboard();
    }

    /**
     * Farmer Dashboard
     */
    @GetMapping("/farmer")
    public ApiResponse<FarmerDashboardResponse> farmerDashboard() {
        return dashboardService.getFarmerDashboard();
    }

    /**
     * Buyer Dashboard
     */
    @GetMapping("/buyer")
    public ApiResponse<BuyerDashboardResponse> buyerDashboard() {
        return dashboardService.getBuyerDashboard();
    }

}