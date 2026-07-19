package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class AuctionCompletedEvent {

    private Long auctionId;

    private String auctionCode;

    private String winnerName;

    private BigDecimal winningBid;

    private AuctionStatus status;

    private String message;

}