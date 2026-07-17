package com.cropmanagement.dto;

import com.cropmanagement.entity.AuctionStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class AuctionResponse {

    private Long id;

    private String auctionCode;

    private String auctionName;

    private LocalDate auctionDate;

    private LocalTime startTime;

    private Integer durationInMinutes;

    private AuctionStatus status;

    private LocalDateTime createdAt;

    private String description;
}