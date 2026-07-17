package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.FarmerDashboardResponse;

public interface DashboardService {

    ApiResponse<FarmerDashboardResponse> getFarmerDashboard();

}