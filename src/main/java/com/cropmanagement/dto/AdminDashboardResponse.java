package com.cropmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {

    private long totalAuctions;

    private long scheduledAuctions;

    private long activeAuctions;

    private long completedAuctions;

    private long cancelledAuctions;

    private long totalFarmers;

    private long totalBuyers;

    private long totalCrops;

    private BigDecimal totalRevenue;

    private List<RecentAuctionResponse> recentAuctions;

    private List<RecentWinnerResponse> recentWinners;

}