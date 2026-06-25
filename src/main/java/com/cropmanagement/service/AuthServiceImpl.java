package com.cropmanagement.service;
import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.LoginRequest;
import com.cropmanagement.dto.LoginResponse;
import com.cropmanagement.dto.RegisterRequest;
import com.cropmanagement.entity.User;
import com.cropmanagement.entity.UserStatus;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.UserRepository;
import com.cropmanagement.security.JwtService;
import com.cropmanagement.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    public ApiResponse<Void> register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException(
                    "Email already exists");
        }

        if (userRepository.existsByMobile(request.getMobile())) {
            throw new RuntimeException("Mobile already exists");
        }

        if (userRepository.existsByAadhaarNumber(
                request.getAadhaarNumber())) {

            throw new RuntimeException(
                    "Aadhaar already exists");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .mobile(request.getMobile())
                .aadhaarNumber(
                        request.getAadhaarNumber())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()))
                .role(request.getRole())
                .status(UserStatus.PENDING)
                .build();

        userRepository.save(user);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Registration successful. Waiting for admin approval.")
                .build();
    }

    @Override
    public ApiResponse<LoginResponse> login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException(
                    "Your account is not active or Account is waiting for admin approval. Please contact the administrator.");
        }
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()));

        String token = jwtService.generateToken(user.getEmail());

        LoginResponse response = LoginResponse.builder()
                .token(token)
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .message("Login Successful")
                .build();

        return ApiResponse.<LoginResponse>builder()
                .success(true)
                .message("Login Successful")
                .data(response)
                .build();
    }
}