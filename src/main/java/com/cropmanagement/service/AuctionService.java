package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AssignAuctionRequest;
import com.cropmanagement.dto.AuctionResponse;
import com.cropmanagement.dto.CreateAuctionRequest;

import java.util.List;

public interface AuctionService {

    ApiResponse<AuctionResponse> createAuction(
            CreateAuctionRequest request);

    ApiResponse<List<AuctionResponse>> getAllAuctions();

    ApiResponse<Void> assignAuctionRequests(
            Long auctionId,
            AssignAuctionRequest request);

}