package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecentAuctionResponse {

    private Long auctionId;

    private String auctionCode;

    private String cropName;

    private String farmerName;

    private AuctionStatus status;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

}