package com.cropmanagement.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AssignAuctionRequest {

    @NotEmpty
    private List<Long> auctionRequestIds;

}