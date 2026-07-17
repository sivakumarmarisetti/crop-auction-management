package com.cropmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AuctionRequestActionRequest {

        @NotBlank(message = "Admin comments are required")
        private String adminComments;

}