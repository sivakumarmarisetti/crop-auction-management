package com.cropmanagement.controller;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AuctionRequestActionRequest;
import com.cropmanagement.dto.AuctionRequestRequest;
import com.cropmanagement.dto.AuctionRequestResponse;
import com.cropmanagement.service.AuctionRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auction-requests")
@RequiredArgsConstructor
public class AuctionRequestController {

    private final AuctionRequestService auctionRequestService;

    @PostMapping
    public ApiResponse<AuctionRequestResponse> requestAuction(
            @Valid @RequestBody AuctionRequestRequest request) {

        return auctionRequestService.requestAuction(request);
    }

    @GetMapping("/my")
    public ApiResponse<List<AuctionRequestResponse>> getMyRequests() {

        return auctionRequestService.getMyRequests();
    }

    @GetMapping("/pending")
    public ApiResponse<List<AuctionRequestResponse>> getPendingRequests() {

        return auctionRequestService.getPendingRequests();
    }

    @PutMapping("/{requestId}/approve")
    public ApiResponse<Void> approveRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody AuctionRequestActionRequest request) {
        System.out.println("Approve endpoint reached");

        auctionRequestService.approveRequest(requestId, request);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Auction request approved successfully.")
                .build();
    }

    @PutMapping("/{requestId}/reject")
    public ApiResponse<Void> rejectRequest(
            @PathVariable Long requestId,
            @Valid @RequestBody AuctionRequestActionRequest request) {

        auctionRequestService.rejectRequest(requestId, request);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Auction request rejected successfully.")
                .build();
    }

}