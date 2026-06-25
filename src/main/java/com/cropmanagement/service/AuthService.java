package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.LoginRequest;
import com.cropmanagement.dto.LoginResponse;
import com.cropmanagement.dto.RegisterRequest;

public interface AuthService {

    ApiResponse<Void> register(RegisterRequest request);
    ApiResponse<LoginResponse> login(LoginRequest request);
}