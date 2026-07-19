package com.cropmanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentWinnerResponse {

    private Long auctionId;

    private String auctionCode;

    private String cropName;

    private String farmerName;

    private String winnerName;

    private BigDecimal winningBid;

    private LocalDateTime completedAt;

}