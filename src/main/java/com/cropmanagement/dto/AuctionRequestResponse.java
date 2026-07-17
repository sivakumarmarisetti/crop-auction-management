package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionRequestStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
  public class AuctionRequestResponse {

    private Long id;

    private String cropName;

    private AuctionRequestStatus status;

    private String farmerRemarks;

    private String adminComments;

    private LocalDateTime requestedAt;

    private LocalDateTime approvedAt;

    private long cropId;

}