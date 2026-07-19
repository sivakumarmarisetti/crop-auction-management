package com.cropmanagement.service;

import com.cropmanagement.dto.BidHistoryResponse;
import com.cropmanagement.dto.BidResponse;
import com.cropmanagement.dto.PlaceBidRequest;
import com.cropmanagement.dto.WinnerResponse;

import java.util.List;

public interface BidService {

    /**
     * Place a bid on an active auction.
     *
     * @param auctionId Auction Id
     * @param buyerId Logged-in Buyer Id
     * @param request Bid Request
     * @return BidResponse
     */
    BidResponse placeBid(Long auctionId, Long buyerId, PlaceBidRequest request);

    /**
     * Get bid history for an auction.
     *
     * @param auctionId Auction Id
     * @return List of bids
     */
    List<BidHistoryResponse> getAuctionBidHistory(Long auctionId);

    /**
     * Get all bids placed by a buyer.
     *
     * @param buyerId Buyer Id
     * @return List of bids
     */
    List<BidHistoryResponse> getBuyerBids(Long buyerId);

    WinnerResponse getAuctionWinner(Long auctionId);

}