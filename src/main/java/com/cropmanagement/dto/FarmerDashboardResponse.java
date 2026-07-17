package com.cropmanagement.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class FarmerDashboardResponse {

    private long totalCrops;

    private long availableCrops;

    private long requestedCrops;

    private long soldCrops;

    private long pendingAuctionRequests;

    private long approvedAuctionRequests;

    private List<CropResponse> recentCrops;

}