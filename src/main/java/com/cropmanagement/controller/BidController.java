package com.cropmanagement.controller;

import com.cropmanagement.dto.BidHistoryResponse;
import com.cropmanagement.dto.BidResponse;
import com.cropmanagement.dto.PlaceBidRequest;
import com.cropmanagement.dto.WinnerResponse;
import com.cropmanagement.security.CurrentUserService;
import com.cropmanagement.service.BidService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;
    private final CurrentUserService currentUserService;

    /**
     * Place Bid
     */
    @PostMapping("/{auctionId}")
    public ResponseEntity<BidResponse> placeBid(
            @PathVariable Long auctionId,
            @Valid @RequestBody PlaceBidRequest request) {

        System.out.println("===== PLACE BID CONTROLLER HIT =====");

        try {
            Long buyerId = currentUserService.getCurrentUserId();

            BidResponse response =
                    bidService.placeBid(auctionId, buyerId, request);

            System.out.println("===== RETURNING SUCCESS =====");

            return new ResponseEntity<>(response, HttpStatus.CREATED);

        } catch (Exception e) {
            System.out.println("===== EXCEPTION =====");
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Auction Bid History
     */
    @GetMapping("/auction/{auctionId}")
    public ResponseEntity<List<BidHistoryResponse>> getAuctionBidHistory(
            @PathVariable Long auctionId) {
        System.out.println("Auction endpoint hit");

        return ResponseEntity.ok(
                bidService.getAuctionBidHistory(auctionId)
        );
    }

    /**
     * Buyer Bid History
     */
    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<List<BidHistoryResponse>> getBuyerBids(
            @PathVariable Long buyerId) {

        return ResponseEntity.ok(
                bidService.getBuyerBids(buyerId)
        );
    }


    @GetMapping("/winner/{auctionId}")
    public ResponseEntity<WinnerResponse> getAuctionWinner(
            @PathVariable Long auctionId) {
        System.out.println("Auction endpoint hit");

        return ResponseEntity.ok(
                bidService.getAuctionWinner(auctionId)
        );
    }

}