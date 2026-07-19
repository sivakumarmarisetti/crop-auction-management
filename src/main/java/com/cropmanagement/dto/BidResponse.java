package com.cropmanagement.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BidResponse {

    private Long bidId;

    private Long auctionId;

    private String auctionCode;

    private Long buyerId;

    private String buyerName;

    private BigDecimal bidAmount;

    private BigDecimal currentHighestBid;

    private LocalDateTime bidTime;

    private String message;

}