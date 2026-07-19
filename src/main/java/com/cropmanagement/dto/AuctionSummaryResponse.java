package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AuctionSummaryResponse {

    private Long auctionId;

    private String auctionCode;

    private String cropName;

    private String category;

    private Double quantity;

    private String farmerName;

    private BigDecimal startingPrice;

    private BigDecimal currentHighestBid;

    private AuctionStatus status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;
}