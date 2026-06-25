package com.cropmanagement.controller;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.LoginRequest;
import com.cropmanagement.dto.LoginResponse;
import com.cropmanagement.dto.RegisterRequest;
import com.cropmanagement.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ApiResponse<Void> register(
            @Valid @RequestBody RegisterRequest request) {

        return authService.register(request);
    }
    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return authService.login(request);
    }
}