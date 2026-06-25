package com.cropmanagement.dto;

import com.cropmanagement.entity.CropStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class CropResponse {

    private Long id;

    private String cropName;

    private String category;

    private Double quantity;

    private Double expectedPrice;

    private LocalDate harvestDate;

    private String description;

    private CropStatus status;
}
