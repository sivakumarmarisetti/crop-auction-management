package com.cropmanagement.service;

import com.cropmanagement.dto.*;

import java.util.List;

public interface AuctionService {

    /**
     * Create a new auction.
     */
    AuctionResponse createAuction(CreateAuctionRequest request);

    /**
     * Get all active auctions.
     */
    List<AuctionSummaryResponse> getAllAuctions();

    /**
     * Get auction details by ID.
     */
    AuctionResponse getAuctionById(Long auctionId);

    /**
     * Update a scheduled auction.
     */
    AuctionResponse updateAuction(Long auctionId, UpdateAuctionRequest request);

    /**
     * Soft delete a scheduled auction.
     */
    void deleteAuction(Long auctionId);

    /**
     * Get all active auctions for buyers.
     */
    List<AuctionSummaryResponse> getActiveAuctions();

}