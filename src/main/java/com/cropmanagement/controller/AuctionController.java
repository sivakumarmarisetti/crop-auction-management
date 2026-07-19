package com.cropmanagement.controller;


import java.util.List;



import com.cropmanagement.dto.AuctionResponse;
import com.cropmanagement.dto.AuctionSummaryResponse;
import com.cropmanagement.dto.CreateAuctionRequest;
import com.cropmanagement.dto.UpdateAuctionRequest;
import com.cropmanagement.service.AuctionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    /**
     * Create Auction
     */
    @PostMapping
    public ResponseEntity<AuctionResponse> createAuction(
            @Valid @RequestBody CreateAuctionRequest request) {
        System.out.println("Create Auction endpoint reached");
        AuctionResponse response = auctionService.createAuction(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * Get All Auctions
     */
    @GetMapping
    public ResponseEntity<List<AuctionSummaryResponse>> getAllAuctions() {

        return ResponseEntity.ok(auctionService.getAllAuctions());
    }

    /**
     * Get Active Auctions (Buyer)
     */
    @GetMapping("/active")
    public ResponseEntity<List<AuctionSummaryResponse>> getActiveAuctions() {

        return ResponseEntity.ok(
                auctionService.getActiveAuctions()
        );
    }

    /**
     * Get Auction By Id
     */
    @GetMapping("/{auctionId}")
    public ResponseEntity<AuctionResponse> getAuctionById(
            @PathVariable Long auctionId) {
        System.out.println("Auction endpoint hit");

        return ResponseEntity.ok(auctionService.getAuctionById(auctionId));
    }

    /**
     * Update Auction
     */
    @PutMapping("/{auctionId}")
    public ResponseEntity<AuctionResponse> updateAuction(
            @PathVariable Long auctionId,
            @Valid @RequestBody UpdateAuctionRequest request) {

        AuctionResponse response =
                auctionService.updateAuction(auctionId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * Delete Auction (Soft Delete)
     */
    @DeleteMapping("/{auctionId}")
    public ResponseEntity<Void> deleteAuction(
            @PathVariable Long auctionId) {

        auctionService.deleteAuction(auctionId);
        return ResponseEntity.noContent().build();
    }

}