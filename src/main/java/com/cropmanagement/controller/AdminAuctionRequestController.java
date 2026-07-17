package com.cropmanagement.controller;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AuctionRequestResponse;
import com.cropmanagement.service.AuctionRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/auction-requests")
@RequiredArgsConstructor
public class AdminAuctionRequestController {

    private final AuctionRequestService auctionRequestService;

    @GetMapping("/pending")
    public ApiResponse<List<AuctionRequestResponse>> getPendingRequests() {

        return auctionRequestService.getPendingRequests();
    }
}