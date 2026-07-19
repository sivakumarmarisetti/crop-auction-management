package com.cropmanagement.service;

import com.cropmanagement.dto.*;
import com.cropmanagement.entity.*;
import com.cropmanagement.repository.*;
import com.cropmanagement.security.CurrentUserService;
import com.cropmanagement.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CropRepository cropRepository;
    private final AuctionRepository auctionRepository;
    private final AuctionRequestRepository auctionRequestRepository;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final BidRepository bidRepository;

    /**
     * ==========================
     * ADMIN DASHBOARD
     * ==========================
     */
    @Override
    public ApiResponse<AdminDashboardResponse> getAdminDashboard() {

        List<RecentAuctionResponse> recentAuctions = auctionRepository
                .findTop5ByActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(this::mapRecentAuction)
                .toList();

        List<RecentWinnerResponse> recentWinners = auctionRepository
                .findTop5ByStatusOrderByEndTimeDesc(AuctionStatus.COMPLETED)
                .stream()
                .map(this::mapRecentWinner)
                .toList();

        AdminDashboardResponse response = AdminDashboardResponse.builder()

                .totalAuctions(
                        auctionRepository.countByActiveTrue())

                .scheduledAuctions(
                        auctionRepository.countByStatusAndActiveTrue(
                                AuctionStatus.SCHEDULED))

                .activeAuctions(
                        auctionRepository.countByStatusAndActiveTrue(
                                AuctionStatus.ACTIVE))

                .completedAuctions(
                        auctionRepository.countByStatusAndActiveTrue(
                                AuctionStatus.COMPLETED))

                .cancelledAuctions(
                        auctionRepository.countByStatusAndActiveTrue(
                                AuctionStatus.CANCELLED))

                .totalFarmers(
                        userRepository.countByRole(Role.FARMER))

                .totalBuyers(
                        userRepository.countByRole(Role.BUYER))

                .totalCrops(
                        cropRepository.count())

                // Can be calculated later from completed auctions
                .totalRevenue(BigDecimal.ZERO)

                .recentAuctions(recentAuctions)

                .recentWinners(recentWinners)

                .build();

        return ApiResponse.<AdminDashboardResponse>builder()
                .success(true)
                .message("Admin dashboard loaded successfully.")
                .data(response)
                .build();
    }

    /**
     * ==========================
     * FARMER DASHBOARD
     * ==========================
     */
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

    /**
     * ==========================
     * BUYER DASHBOARD
     * (Implement Later)
     * ==========================
     */
    @Override
    public ApiResponse<BuyerDashboardResponse> getBuyerDashboard() {

        User buyer = currentUserService.getCurrentUser();

        List<RecentBidResponse> recentBids = bidRepository
                .findTop5ByBuyerOrderByBidTimeDesc(buyer)
                .stream()
                .map(this::mapRecentBid)
                .toList();

        BuyerDashboardResponse response = BuyerDashboardResponse.builder()
                .totalBids(
                        bidRepository.countByBuyer(buyer))
                .auctionsParticipated(
                        bidRepository.countDistinctAuctions(buyer))
                .auctionsWon(
                        bidRepository.countWonAuctions(buyer))
                .activeBids(
                        bidRepository.countByBuyerAndAuctionStatus(
                                buyer,
                                AuctionStatus.ACTIVE))
                .recentBids(recentBids)
                .build();

        return ApiResponse.<BuyerDashboardResponse>builder()
                .success(true)
                .message("Buyer dashboard loaded successfully.")
                .data(response)
                .build();
    }

    /**
     * ==========================
     * MAPPERS
     * ==========================
     */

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

    private RecentAuctionResponse mapRecentAuction(Auction auction) {

        return RecentAuctionResponse.builder()
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .cropName(
                        auction.getAuctionRequest()
                                .getCrop()
                                .getCropName())
                .farmerName(
                        auction.getAuctionRequest()
                                .getCrop()
                                .getFarmer()
                                .getName())
                .status(auction.getStatus())
                .startTime(auction.getStartTime())
                .endTime(auction.getEndTime())
                .build();
    }

    private RecentWinnerResponse mapRecentWinner(Auction auction) {

        return RecentWinnerResponse.builder()
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .cropName(
                        auction.getAuctionRequest().getCrop().getCropName())
                .farmerName(
                        auction.getAuctionRequest().getFarmer().getName())
                .winnerName(
                        auction.getHighestBidder() != null
                                ? auction.getHighestBidder().getName()
                                : "No Winner")
                .winningBid(auction.getCurrentHighestBid())
                .completedAt(auction.getEndTime())
                .build();
    }

    private RecentBidResponse mapRecentBid(Bid bid) {

        return RecentBidResponse.builder()
                .auctionId(bid.getAuction().getId())
                .auctionCode(bid.getAuction().getAuctionCode())
                .cropName(
                        bid.getAuction()
                                .getAuctionRequest()
                                .getCrop()
                                .getCropName())
                .bidAmount(bid.getBidAmount())
                .bidTime(bid.getBidTime())
                .auctionStatus(
                        bid.getAuction()
                                .getStatus()
                                .name())
                .build();
    }
}