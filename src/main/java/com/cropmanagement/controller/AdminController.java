package com.cropmanagement.controller;
import com.cropmanagement.dto.AdminDashboardResponse;
import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.UserResponse;
import com.cropmanagement.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/dashboard")
    public ApiResponse<AdminDashboardResponse> getDashboard() {

        return adminService.getDashboard();

    }

    @GetMapping("/users/pending")
    public ApiResponse<List<UserResponse>> getPendingUsers() {
        return adminService.getPendingUsers();
    }

    @PutMapping("/users/{id}/approve")
    public ApiResponse<Void> approveUser(@PathVariable Long id) {
        return adminService.approveUser(id);
    }

    @PutMapping("/users/{id}/reject")
    public ApiResponse<Void> rejectUser(@PathVariable Long id) {
        return adminService.rejectUser(id);
    }

}