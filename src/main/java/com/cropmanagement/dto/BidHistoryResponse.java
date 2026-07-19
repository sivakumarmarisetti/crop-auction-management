package com.cropmanagement.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class BidHistoryResponse {

    private Long bidId;

    private String buyerName;

    private BigDecimal bidAmount;

    private LocalDateTime bidTime;

}