package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AssignAuctionRequest;
import com.cropmanagement.dto.AuctionResponse;
import com.cropmanagement.dto.CreateAuctionRequest;
import com.cropmanagement.entity.*;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.AuctionRepository;
import com.cropmanagement.repository.AuctionRequestRepository;
import com.cropmanagement.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuctionServiceImpl implements AuctionService {

    private final AuctionRepository auctionRepository;
    private final CurrentUserService currentUserService;
    private final AuctionRequestRepository  auctionRequestRepository;


    @Override
    public ApiResponse<AuctionResponse> createAuction(
            CreateAuctionRequest request) {

        User admin = currentUserService.getCurrentUser();

        Auction auction = Auction.builder()
                .auctionName(request.getAuctionName())
                .description(request.getDescription())
                .auctionDate(request.getAuctionDate())
                .startTime(request.getStartTime())
                .durationInMinutes(request.getDurationInMinutes())
                .status(AuctionStatus.SCHEDULED)
                .createdBy(admin)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .active(true)
                .build();

        Auction savedAuction = auctionRepository.save(auction);

        String auctionCode = generateAuctionCode(savedAuction.getId());

        savedAuction.setAuctionCode(auctionCode);

        savedAuction = auctionRepository.save(savedAuction);

        return ApiResponse.<AuctionResponse>builder()
                .success(true)
                .message("Auction created successfully.")
                .data(mapToResponse(savedAuction))
                .build();
    }

    @Override
    public ApiResponse<List<AuctionResponse>> getAllAuctions() {

        List<AuctionResponse> response = auctionRepository
                .findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<AuctionResponse>>builder()
                .success(true)
                .message("Auctions fetched successfully.")
                .data(response)
                .build();
    }

    @Transactional
    @Override
    public ApiResponse<Void> assignAuctionRequests(
            Long auctionId,
            AssignAuctionRequest request) {

        // Validate duplicate request IDs
        if (request.getAuctionRequestIds().size() !=
                new HashSet<>(request.getAuctionRequestIds()).size()) {

            throw new BadRequestException(
                    "Duplicate auction request IDs are not allowed.");
        }

        // Validate auction exists
        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Auction not found."));

        // Validate auction status
        if (auction.getStatus() != AuctionStatus.SCHEDULED) {
            throw new BadRequestException(
                    "Auction requests can only be assigned to a scheduled auction.");
        }

        // Fetch auction requests
        List<AuctionRequest> auctionRequests =
                auctionRequestRepository.findAllByIdIn(
                        request.getAuctionRequestIds());

        // Validate all request IDs exist
        if (auctionRequests.size() != request.getAuctionRequestIds().size()) {
            throw new BadRequestException(
                    "One or more auction requests were not found.");
        }

        // Find next available lot number
        int lotNumber = auctionRequestRepository
                .findTopByAuctionIdOrderByLotNumberDesc(auctionId)
                .map(existingRequest -> existingRequest.getLotNumber() + 1)
                .orElse(1);

        // Validate and assign
        for (AuctionRequest auctionRequest : auctionRequests) {

            if (auctionRequest.getStatus() != AuctionRequestStatus.APPROVED) {
                throw new BadRequestException(
                        "Only approved auction requests can be assigned.");
            }

            if (auctionRequest.getAuction() != null) {
                throw new BadRequestException(
                        "Auction request is already assigned to another auction.");
            }

            if (auctionRequest.getCrop().getStatus() != CropStatus.AVAILABLE) {
                throw new BadRequestException(
                        "Crop is no longer available for auction.");
            }

            auctionRequest.setAuction(auction);
            auctionRequest.setLotNumber(lotNumber++);
        }

        auctionRequestRepository.saveAll(auctionRequests);

        return ApiResponse.<Void>builder()
                .success(true)
                .message(auctionRequests.size()
                        + " auction request(s) assigned successfully.")
                .build();
    }
    private String generateAuctionCode(Long id) {
        return String.format(
                "AUC-%d-%05d",
                LocalDateTime.now().getYear(),
                id
        );
    }

    private AuctionResponse mapToResponse(Auction auction) {

        return AuctionResponse.builder()
                .id(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .auctionName(auction.getAuctionName())
                .description(auction.getDescription())
                .auctionDate(auction.getAuctionDate())
                .startTime(auction.getStartTime())
                .durationInMinutes(auction.getDurationInMinutes())
                .status(auction.getStatus())
                .createdAt(auction.getCreatedAt())
                .build();
    }
}