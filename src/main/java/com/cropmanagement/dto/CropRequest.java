package com.cropmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CropRequest {

    @NotBlank
    private String cropName;

    @NotBlank
    private String category;

    @Positive
    private Double quantity;

    @Positive
    private Double expectedPrice;

    @NotNull
    private LocalDate harvestDate;

    private String description;
}
