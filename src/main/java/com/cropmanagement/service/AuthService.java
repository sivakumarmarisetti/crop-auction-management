package com.cropmanagement.service;

import com.cropmanagement.dto.*;

public interface AuthService {

    ApiResponse<Void> registerFarmer(
            FarmerRegisterRequest request);

    ApiResponse<Void> registerBuyer(
            BuyerRegisterRequest request);
    ApiResponse<LoginResponse> login(LoginRequest request);


}