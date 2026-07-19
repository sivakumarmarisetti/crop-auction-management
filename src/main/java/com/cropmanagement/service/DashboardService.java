package com.cropmanagement.service;

import com.cropmanagement.dto.AdminDashboardResponse;
import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.BuyerDashboardResponse;
import com.cropmanagement.dto.FarmerDashboardResponse;

public interface DashboardService {

    ApiResponse<AdminDashboardResponse> getAdminDashboard();

    ApiResponse<FarmerDashboardResponse> getFarmerDashboard();

    ApiResponse<BuyerDashboardResponse> getBuyerDashboard();

}