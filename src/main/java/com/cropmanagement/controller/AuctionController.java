package com.cropmanagement.controller;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AssignAuctionRequest;
import com.cropmanagement.dto.AuctionResponse;
import com.cropmanagement.dto.CreateAuctionRequest;
import com.cropmanagement.service.AuctionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    @PostMapping
    public ApiResponse<AuctionResponse> createAuction(
            @Valid @RequestBody CreateAuctionRequest request) {

        return auctionService.createAuction(request);
    }

    @GetMapping
    public ApiResponse<List<AuctionResponse>> getAllAuctions() {

        return auctionService.getAllAuctions();
    }

    @PostMapping("/{auctionId}/requests")
    public ApiResponse<Void> assignAuctionRequests(
            @PathVariable Long auctionId,
            @RequestBody @Valid AssignAuctionRequest request) {

        return auctionService.assignAuctionRequests(
                auctionId,
                request);
    }

}