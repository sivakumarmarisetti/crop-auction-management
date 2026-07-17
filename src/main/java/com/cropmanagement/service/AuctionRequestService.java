package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.AuctionRequestActionRequest;
import com.cropmanagement.dto.AuctionRequestRequest;
import com.cropmanagement.dto.AuctionRequestResponse;

import java.util.List;

public interface AuctionRequestService {

    ApiResponse<AuctionRequestResponse> requestAuction(
            AuctionRequestRequest request);

    ApiResponse<List<AuctionRequestResponse>> getMyRequests();

    ApiResponse<List<AuctionRequestResponse>> getPendingRequests();

    void approveRequest(
            Long requestId,
            AuctionRequestActionRequest request);

    void rejectRequest(
            Long requestId,
            AuctionRequestActionRequest request);

}
