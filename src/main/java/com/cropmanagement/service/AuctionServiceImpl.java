package com.cropmanagement.service;

import com.cropmanagement.dto.*;
import com.cropmanagement.entity.*;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.AuctionRepository;
import com.cropmanagement.repository.AuctionRequestRepository;
import com.cropmanagement.security.CurrentUserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;


import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AuctionServiceImpl implements AuctionService {

    private final AuctionRepository auctionRepository;
    private final AuctionRequestRepository auctionRequestRepository;
    private final EmailService emailService;

    @Override
    public AuctionResponse createAuction(CreateAuctionRequest request) {

        AuctionRequest auctionRequest = auctionRequestRepository
                .findById(request.getAuctionRequestId())
                .orElseThrow(() ->
                        new RuntimeException("Auction Request not found"));

        if (auctionRequest.getStatus() != AuctionRequestStatus.APPROVED) {
            throw new RuntimeException("Only approved auction requests can create auction.");
        }

        if (auctionRepository.existsByAuctionRequestId(request.getAuctionRequestId())) {
            throw new RuntimeException("Auction already exists for this request.");
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new RuntimeException("End time must be after start time.");
        }

        Auction auction = new Auction();

        auction.setAuctionCode(generateAuctionCode());
        auction.setAuctionRequest(auctionRequest);

        auction.setStartingPrice(request.getStartingPrice());
        auction.setCurrentHighestBid(request.getStartingPrice());

        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());

        auction.setStatus(AuctionStatus.SCHEDULED);
        auction.setActive(true);

        Auction savedAuction = auctionRepository.save(auction);
        emailService.sendAuctionCreatedEmails(savedAuction);

        auctionRequest.setAuction(savedAuction);
        auctionRequestRepository.save(auctionRequest);

        return mapToAuctionResponse(savedAuction);
    }

    /**
     * Generate unique auction code
     */
    private String generateAuctionCode() {

        return "AUC-" +
                UUID.randomUUID()
                        .toString()
                        .substring(0, 8)
                        .toUpperCase();
    }

    @Override
    @Transactional
    public List<AuctionSummaryResponse> getAllAuctions() {

        List<Auction> auctions = auctionRepository.findByActiveTrue();

        return auctions.stream()
                .map(this::mapToAuctionSummaryResponse)
                .toList();
    }

    @Override
    @Transactional
    public AuctionResponse getAuctionById(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Auction not found with id : " + auctionId));

        return mapToAuctionResponse(auction);
    }

    @Override
    @Transactional
    public List<AuctionSummaryResponse> getActiveAuctions() {

        return auctionRepository
                .findByStatusAndActiveTrueOrderByEndTimeAsc(AuctionStatus.ACTIVE)
                .stream()
                .map(this::mapToAuctionSummaryResponse)
                .toList();
    }

    /**
     * Convert Auction Entity to AuctionResponse
     */
    private AuctionResponse mapToAuctionResponse(Auction auction) {

        AuctionRequest auctionRequest = auction.getAuctionRequest();
        Crop crop = auctionRequest.getCrop();
        User farmer = auctionRequest.getFarmer();

        return AuctionResponse.builder()
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .auctionRequestId(auctionRequest.getId())
                .cropName(crop.getCropName())
                .category(crop.getCategory())
                .quantity(crop.getQuantity())
                .farmerName(farmer.getName())
                .startingPrice(auction.getStartingPrice())
                .currentHighestBid(auction.getCurrentHighestBid())
                .highestBidder(
                        auction.getHighestBidder() != null
                                ? auction.getHighestBidder().getName()
                                : null
                )
                .status(auction.getStatus())
                .startTime(auction.getStartTime())
                .endTime(auction.getEndTime())
                .build();
    }

    /**
     * Convert Auction Entity to AuctionSummaryResponse
     */
    private AuctionSummaryResponse mapToAuctionSummaryResponse(Auction auction) {

        AuctionRequest auctionRequest = auction.getAuctionRequest();
        Crop crop = auctionRequest.getCrop();
        User farmer = auctionRequest.getFarmer();

        return AuctionSummaryResponse.builder()
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .cropName(crop.getCropName())
                .category(crop.getCategory())
                .quantity(crop.getQuantity())
                .farmerName(farmer.getName())
                .startingPrice(auction.getStartingPrice())
                .currentHighestBid(auction.getCurrentHighestBid())
                .status(auction.getStatus())
                .startTime(auction.getStartTime())
                .endTime(auction.getEndTime())
                .build();
    }

    @Override
    public AuctionResponse updateAuction(Long auctionId, UpdateAuctionRequest request) {

        Auction auction = auctionRepository.findByIdAndActiveTrue(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found with id : " + auctionId));

        validateScheduledAuction(auction);

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new RuntimeException("End time must be after start time.");
        }

        auction.setStartingPrice(request.getStartingPrice());

        // If bidding has not started, keep highest bid same as starting price
        if (auction.getCurrentHighestBid() == null ||
                auction.getCurrentHighestBid().compareTo(auction.getStartingPrice()) == 0) {
            auction.setCurrentHighestBid(request.getStartingPrice());
        }

        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());

        Auction updatedAuction = auctionRepository.save(auction);

        return mapToAuctionResponse(updatedAuction);
    }

    @Override
    public void deleteAuction(Long auctionId) {

        Auction auction = auctionRepository.findByIdAndActiveTrue(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found with id : " + auctionId));

        validateScheduledAuction(auction);

        auction.setActive(false);

        AuctionRequest auctionRequest = auction.getAuctionRequest();
        auctionRequest.setAuction(null);

        auctionRepository.save(auction);
        auctionRequestRepository.save(auctionRequest);
    }

    /**
     * Validate whether auction can be modified.
     */
    private void validateScheduledAuction(Auction auction) {

        if (!Boolean.TRUE.equals(auction.getActive())) {
            throw new RuntimeException("Auction has already been deleted.");
        }

        if (auction.getStatus() != AuctionStatus.SCHEDULED) {
            throw new RuntimeException(
                    "Only scheduled auctions can be updated or deleted.");
        }
    }
}
