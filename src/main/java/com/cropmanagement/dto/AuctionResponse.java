package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class AuctionResponse {

    private Long auctionId;

    private String auctionCode;

    private Long auctionRequestId;

    private String cropName;

    private String category;

    private Double quantity;

    private String farmerName;

    private BigDecimal startingPrice;

    private BigDecimal currentHighestBid;

    private String highestBidder;

    private AuctionStatus status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

}