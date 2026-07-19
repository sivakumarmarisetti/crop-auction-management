package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class AuctionBidEvent {

    private Long auctionId;

    private String auctionCode;

    private String buyerName;

    private BigDecimal bidAmount;

    private BigDecimal currentHighestBid;

    private AuctionStatus status;

    private LocalDateTime bidTime;

}