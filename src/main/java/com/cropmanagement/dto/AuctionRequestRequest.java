package com.cropmanagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuctionRequestRequest {

    @NotNull(message = "Crop Id is required")
    private Long cropId;

    private String farmerRemarks;

}