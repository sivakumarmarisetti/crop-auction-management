package com.cropmanagement.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
public class CreateAuctionRequest {

    @NotBlank(message = "Auction name is required")
    private String auctionName;

    @NotNull(message = "Auction date is required")
    @Future(message = "Auction date must be in future")
    private LocalDate auctionDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "Duration is required")
    @Min(value = 30, message = "Auction duration should be at least 30 minutes")
    private Integer durationInMinutes;

    private String description;
}