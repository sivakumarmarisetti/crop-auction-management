package com.cropmanagement.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuyerDashboardResponse {

    private long totalBids;

    private long auctionsParticipated;

    private long auctionsWon;

    private long activeBids;

    private List<RecentBidResponse> recentBids;

}