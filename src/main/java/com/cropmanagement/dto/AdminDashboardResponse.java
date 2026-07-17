package com.cropmanagement.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AdminDashboardResponse {

    private Long pendingUsers;

    private Long pendingAuctionRequests;

    private Long totalFarmers;

    private Long totalBuyers;

    private Long totalAuctions;

}