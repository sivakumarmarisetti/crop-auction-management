package com.cropmanagement.service;

import com.cropmanagement.dto.AdminDashboardResponse;
import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.UserResponse;
import com.cropmanagement.entity.User;

import java.util.List;

public interface AdminService {

    ApiResponse<List<UserResponse>> getPendingUsers();

    ApiResponse<Void> approveUser(Long userId);

    ApiResponse<Void> rejectUser(Long userId);

    ApiResponse<AdminDashboardResponse> getDashboard();
}