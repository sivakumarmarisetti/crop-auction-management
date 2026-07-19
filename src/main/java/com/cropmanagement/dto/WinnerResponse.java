package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class WinnerResponse {

    private Long auctionId;

    private String auctionCode;

    private String cropName;

    private String farmerName;

    private String winnerName;

    private BigDecimal winningBid;

    private LocalDateTime auctionEndTime;

    private AuctionStatus status;

}