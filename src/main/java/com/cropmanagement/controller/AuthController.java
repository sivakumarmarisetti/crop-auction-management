package com.cropmanagement.controller;

import com.cropmanagement.dto.*;
import com.cropmanagement.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/farmer")
    public ApiResponse<Void> registerFarmer(
            @Valid @RequestBody FarmerRegisterRequest request) {
        System.out.println("===== REGISTER FARMER CONTROLLER HIT =====");
        return authService.registerFarmer(request);
    }

    @PostMapping("/register/buyer")
    public ApiResponse<Void> registerBuyer(
            @Valid @RequestBody BuyerRegisterRequest request) {

        return authService.registerBuyer(request);
    }
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}