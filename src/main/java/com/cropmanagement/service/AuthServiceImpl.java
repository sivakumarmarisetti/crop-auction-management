package com.cropmanagement.service;
import com.cropmanagement.dto.*;
import com.cropmanagement.entity.Buyer;
import com.cropmanagement.entity.Role;
import com.cropmanagement.entity.User;
import com.cropmanagement.entity.UserStatus;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.BuyerRepository;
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
    private final BuyerRepository buyerRepository;

    @Override
    public ApiResponse<Void> registerFarmer(
            FarmerRegisterRequest request) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {

            throw new BadRequestException(
                    "Password and Confirm Password do not match.");

        }
        validateUniqueUser(
                request.getEmail(),
                request.getMobile(),
                request.getAadhaarNumber());
        User farmer = buildUser(
                request.getName(),
                request.getEmail(),
                request.getMobile(),
                request.getAadhaarNumber(),
                request.getPassword(),
                Role.FARMER);

        userRepository.save(farmer);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Farmer registered successfully. Waiting for admin approval.")
                .build();
    }

    @Override
    public ApiResponse<Void> registerBuyer(
            BuyerRegisterRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {

            throw new BadRequestException(
                    "Password and Confirm Password do not match.");

        }

        validateUniqueUser(
                request.getEmail(),
                request.getMobile(),
                request.getAadhaarNumber());

        User buyerUser = buildUser(
                request.getName(),
                request.getEmail(),
                request.getMobile(),
                request.getAadhaarNumber(),
                request.getPassword(),
                Role.BUYER);

        buyerUser = userRepository.save(buyerUser);

        Buyer buyer = Buyer.builder()
                .companyName(request.getCompanyName())
                .user(buyerUser)
                .build();

        buyerRepository.save(buyer);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Buyer registered successfully. Waiting for admin approval.")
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

    private void validateUniqueUser(
            String email,
            String mobile,
            String aadhaarNumber) {

        if (userRepository.existsByEmail(email)) {
            throw new BadRequestException("Email already exists");
        }

        if (userRepository.existsByMobile(mobile)) {
            throw new BadRequestException("Mobile already exists");
        }

        if (userRepository.existsByAadhaarNumber(aadhaarNumber)) {
            throw new BadRequestException("Aadhaar already exists");
        }
    }

    private User buildUser(
            String name,
            String email,
            String mobile,
            String aadhaarNumber,
            String password,
            Role role) {

        return User.builder()
                .name(name)
                .email(email)
                .mobile(mobile)
                .aadhaarNumber(aadhaarNumber)
                .password(passwordEncoder.encode(password))
                .role(role)
                .status(UserStatus.PENDING)
                .build();
    }
}