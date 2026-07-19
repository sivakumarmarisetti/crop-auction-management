package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AuctionRequestActionRequest;
import com.cropmanagement.dto.AuctionRequestRequest;
import com.cropmanagement.dto.AuctionRequestResponse;
import com.cropmanagement.entity.AuctionRequest;
import com.cropmanagement.entity.AuctionRequestStatus;
import com.cropmanagement.entity.Crop;
import com.cropmanagement.entity.CropStatus;
import com.cropmanagement.entity.User;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.AuctionRequestRepository;
import com.cropmanagement.repository.CropRepository;
import com.cropmanagement.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuctionRequestServiceImpl implements AuctionRequestService {

    private final AuctionRequestRepository auctionRequestRepository;
    private final CropRepository cropRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    @Override
    public ApiResponse<AuctionRequestResponse> requestAuction(
            AuctionRequestRequest request) {
        System.out.println("===== REQUEST AUCTION =====");
        System.out.println("Current User: " + currentUserService.getCurrentUser().getEmail());
        System.out.println("Crop Id: " + request.getCropId());

        User farmer = currentUserService.getCurrentUser();

        Crop crop = cropRepository.findById(request.getCropId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Crop not found."));

        if (!crop.getFarmer().getId().equals(farmer.getId())) {
            throw new BadRequestException(
                    "You can request auction only for your own crop.");
        }

        if (crop.getStatus() != CropStatus.AVAILABLE) {
            throw new BadRequestException(
                    "Crop is not available for auction request.");
        }

        List<AuctionRequestStatus> activeStatuses = List.of(
                AuctionRequestStatus.REQUESTED,
                AuctionRequestStatus.APPROVED,
                AuctionRequestStatus.SCHEDULED
        );

        auctionRequestRepository
                .findFirstByCropIdAndStatusIn(
                        crop.getId(),
                        activeStatuses)
                .ifPresent(existingRequest -> {
                    throw new BadRequestException(
                            "An active auction request already exists for this crop.");
                });

        AuctionRequest auctionRequest = AuctionRequest.builder()
                .crop(crop)
                .farmer(farmer)
                .status(AuctionRequestStatus.REQUESTED)
                .farmerRemarks(request.getFarmerRemarks())
                .requestedAt(LocalDateTime.now())
                .build();

        AuctionRequest savedRequest =
                auctionRequestRepository.save(auctionRequest);

        // Update crop status
        crop.setStatus(CropStatus.AUCTION_REQUESTED);
        cropRepository.save(crop);

        return ApiResponse.<AuctionRequestResponse>builder()
                .success(true)
                .message("Auction request submitted successfully.")
                .data(mapToResponse(savedRequest))
                .build();
    }

    @Override
    public ApiResponse<List<AuctionRequestResponse>> getMyRequests() {

        User farmer = currentUserService.getCurrentUser();

        List<AuctionRequestResponse> responses = auctionRequestRepository
                .findByFarmerIdOrderByRequestedAtDesc(farmer.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<AuctionRequestResponse>>builder()
                .success(true)
                .message("Auction requests fetched successfully.")
                .data(responses)
                .build();
    }

    @Override
    public ApiResponse<List<AuctionRequestResponse>> getPendingRequests() {

        List<AuctionRequestResponse> responses = auctionRequestRepository
                .findByStatus(AuctionRequestStatus.REQUESTED)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<AuctionRequestResponse>>builder()
                .success(true)
                .message("Pending auction requests fetched successfully.")
                .data(responses)
                .build();
    }

    @Override
    public void approveRequest(
            Long requestId,
            AuctionRequestActionRequest request) {

        AuctionRequest auctionRequest = auctionRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Auction request not found."));

        if (auctionRequest.getStatus() != AuctionRequestStatus.REQUESTED) {
            throw new BadRequestException(
                    "Only requested auction requests can be approved.");
        }

        User admin = currentUserService.getCurrentUser();

        auctionRequest.setStatus(AuctionRequestStatus.APPROVED);
        auctionRequest.setAdminComments(request.getAdminComments());
        auctionRequest.setApprovedAt(LocalDateTime.now());
        auctionRequest.setApprovedBy(admin);

        Crop crop = auctionRequest.getCrop();
        crop.setStatus(CropStatus.AUCTION_REQUESTED);

        cropRepository.save(crop);
        auctionRequestRepository.save(auctionRequest);

    }

    @Override
    public void rejectRequest(
            Long requestId,
            AuctionRequestActionRequest request) {

        AuctionRequest auctionRequest = auctionRequestRepository
                .findById(requestId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Auction request not found."));

        if (auctionRequest.getStatus() != AuctionRequestStatus.REQUESTED) {
            throw new BadRequestException(
                    "Only requested auction requests can be rejected.");
        }

        User admin = currentUserService.getCurrentUser();

        auctionRequest.setStatus(AuctionRequestStatus.REJECTED);
        auctionRequest.setAdminComments(request.getAdminComments());
        auctionRequest.setApprovedAt(LocalDateTime.now());
        auctionRequest.setApprovedBy(admin);

        Crop crop = auctionRequest.getCrop();
        crop.setStatus(CropStatus.AVAILABLE);

        cropRepository.save(crop);
        auctionRequestRepository.save(auctionRequest);

    }

    private AuctionRequestResponse mapToResponse(
            AuctionRequest auctionRequest) {

        return AuctionRequestResponse.builder()
                .id(auctionRequest.getId())
                .cropId(auctionRequest.getCrop().getId())
                .cropName(auctionRequest.getCrop().getCropName())
                .status(auctionRequest.getStatus())
                .farmerRemarks(auctionRequest.getFarmerRemarks())
                .adminComments(auctionRequest.getAdminComments())
                .requestedAt(auctionRequest.getRequestedAt())
                .approvedAt(auctionRequest.getApprovedAt())
                .build();
    }
}
