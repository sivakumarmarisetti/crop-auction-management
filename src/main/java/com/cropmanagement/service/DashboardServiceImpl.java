package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.CropResponse;
import com.cropmanagement.dto.FarmerDashboardResponse;
import com.cropmanagement.entity.AuctionRequestStatus;
import com.cropmanagement.entity.Crop;
import com.cropmanagement.entity.CropStatus;
import com.cropmanagement.entity.User;
import com.cropmanagement.repository.AuctionRequestRepository;
import com.cropmanagement.repository.CropRepository;
import com.cropmanagement.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CropRepository cropRepository;

    private final AuctionRequestRepository auctionRequestRepository;

    private final CurrentUserService currentUserService;

    @Override
    public ApiResponse<FarmerDashboardResponse> getFarmerDashboard() {

        User farmer = currentUserService.getCurrentUser();

        List<CropResponse> recentCrops = cropRepository
                .findTop5ByFarmerOrderByCreatedAtDesc(farmer)
                .stream()
                .map(this::mapCrop)
                .toList();

        FarmerDashboardResponse response = FarmerDashboardResponse.builder()

                .totalCrops(
                        cropRepository.countByFarmer(farmer))

                .availableCrops(
                        cropRepository.countByFarmerAndStatus(
                                farmer,
                                CropStatus.AVAILABLE))

                .requestedCrops(
                        cropRepository.countByFarmerAndStatus(
                                farmer,
                                CropStatus.AUCTION_REQUESTED))

                .soldCrops(
                        cropRepository.countByFarmerAndStatus(
                                farmer,
                                CropStatus.SOLD))

                .pendingAuctionRequests(
                        auctionRequestRepository.countByFarmerIdAndStatus(
                                farmer.getId(),
                                AuctionRequestStatus.REQUESTED))

                .approvedAuctionRequests(
                        auctionRequestRepository.countByFarmerIdAndStatus(
                                farmer.getId(),
                                AuctionRequestStatus.APPROVED))

                .recentCrops(recentCrops)

                .build();

        return ApiResponse.<FarmerDashboardResponse>builder()
                .success(true)
                .message("Dashboard loaded successfully.")
                .data(response)
                .build();

    }

    private CropResponse mapCrop(Crop crop) {

        return CropResponse.builder()
                .id(crop.getId())
                .cropName(crop.getCropName())
                .category(crop.getCategory())
                .quantity(crop.getQuantity())
                .expectedPrice(crop.getExpectedPrice())
                .harvestDate(crop.getHarvestDate())
                .description(crop.getDescription())
                .status(crop.getStatus())
                .build();

    }

}