package com.cropmanagement.service;
import com.cropmanagement.dto.AdminDashboardResponse;
import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.UserResponse;
import com.cropmanagement.entity.AuctionRequestStatus;
import com.cropmanagement.entity.Role;
import com.cropmanagement.entity.User;
import com.cropmanagement.entity.UserStatus;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.AuctionRepository;
import com.cropmanagement.repository.AuctionRequestRepository;
import com.cropmanagement.repository.UserRepository;
import com.cropmanagement.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl
        implements AdminService {

    private final UserRepository userRepository;

    private final AuctionRequestRepository auctionRequestRepository;

    private final AuctionRepository auctionRepository;

    @Override
    public ApiResponse<AdminDashboardResponse> getDashboard() {

        AdminDashboardResponse response =
                AdminDashboardResponse.builder()

                        .pendingUsers(
                                userRepository.countByStatus(
                                        UserStatus.PENDING))

                        .pendingAuctionRequests(
                                auctionRequestRepository.countByStatus(
                                        AuctionRequestStatus.REQUESTED))

                        .totalFarmers(
                                userRepository.countByRole(
                                        Role.FARMER))

                        .totalBuyers(
                                userRepository.countByRole(
                                        Role.BUYER))

                        .totalAuctions(
                                auctionRepository.count())

                        .build();

        return ApiResponse.<AdminDashboardResponse>builder()

                .success(true)

                .message("Dashboard loaded successfully.")

                .data(response)

                .build();

    }

    @Override
    public ApiResponse<List<UserResponse>> getPendingUsers() {

        List<UserResponse> users = userRepository
                .findByStatus(UserStatus.PENDING)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<UserResponse>>builder()
                .success(true)
                .message("Pending users fetched successfully.")
                .data(users)
                .build();
    }

    @Override
    public ApiResponse<Void> approveUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        user.setStatus(UserStatus.ACTIVE);

        userRepository.save(user);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("User approved successfully.")
                .build();
    }

    @Override
    public ApiResponse<Void> rejectUser(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        user.setStatus(UserStatus.REJECTED);

        userRepository.save(user);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("User rejected successfully.")
                .build();
    }

    private UserResponse mapToResponse(User user) {

        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .mobile(user.getMobile())
                .aadhaarNumber(user.getAadhaarNumber())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }
}