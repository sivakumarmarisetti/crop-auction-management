package com.cropmanagement.service;

import com.cropmanagement.dto.*;
import com.cropmanagement.entity.*;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.BidNotAllowedException;
import com.cropmanagement.repository.AuctionRepository;
import com.cropmanagement.repository.BidRepository;
import com.cropmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BidServiceImpl implements BidService {

    private final BidRepository bidRepository;
    private final AuctionRepository auctionRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    public BidResponse placeBid(Long auctionId,
                                Long buyerId,
                                PlaceBidRequest request) {

        Auction auction = auctionRepository.findByIdAndActiveTrue(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found."));
        System.out.println("1. Auction fetched");

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() ->
                        new RuntimeException("Buyer not found."));

        validateAuction(auction);

        if (auction.getHighestBidder() != null
                && auction.getHighestBidder().getId().equals(buyer.getId())) {

            throw new BidNotAllowedException(
                    "You already have the highest bid. Wait until another buyer places a higher bid."
            );
        }

        validateBidAmount(auction, request.getBidAmount());

        Bid bid = Bid.builder()
                .auction(auction)
                .buyer(buyer)
                .bidAmount(request.getBidAmount())
                .bidTime(LocalDateTime.now())
                .build();

        Bid savedBid = bidRepository.save(bid);
        System.out.println("2. Bid saved");

        auction.setCurrentHighestBid(savedBid.getBidAmount());
        auction.setHighestBidder(buyer);

        auctionRepository.save(auction);
        System.out.println("3. Auction updated");



// ------------------------------
// STEP 2: Create Event
// ------------------------------
        AuctionBidEvent event = AuctionBidEvent.builder()
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .buyerName(buyer.getName())
                .bidAmount(savedBid.getBidAmount())
                .currentHighestBid(auction.getCurrentHighestBid())
                .status(auction.getStatus())
                .bidTime(savedBid.getBidTime())
                .build();

// ------------------------------
// STEP 3: Broadcast Event
// ------------------------------
        messagingTemplate.convertAndSend(
                "/topic/auction/" + auction.getId(),
                event
        );
        System.out.println("4. WebSocket sent");
        System.out.println("5. Returning response");

        return BidResponse.builder()
                .bidId(savedBid.getId())
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .buyerId(buyer.getId())
                .buyerName(buyer.getName())
                .bidAmount(savedBid.getBidAmount())
                .currentHighestBid(auction.getCurrentHighestBid())
                .bidTime(savedBid.getBidTime())
                .message("Bid placed successfully.")
                .build();
    }

    /**
     * Validate Auction Status
     */
    private void validateAuction(Auction auction) {

        if (auction.getStatus() == AuctionStatus.COMPLETED) {
            throw new BadRequestException("Auction already completed.");
        }

        if (auction.getStatus() == AuctionStatus.CANCELLED) {
            throw new BadRequestException("Auction cancelled.");
        }

        if (!Boolean.TRUE.equals(auction.getActive())) {
            throw new BadRequestException("Auction is inactive.");
        }

        if (auction.getStatus() != AuctionStatus.ACTIVE) {
            throw new BadRequestException("Auction is not active.");
        }
    }

    /**
     * Validate Bid Amount
     */
    private void validateBidAmount(Auction auction,
                                   java.math.BigDecimal bidAmount) {

        if (bidAmount.compareTo(auction.getStartingPrice()) <= 0) {
            throw new RuntimeException(
                    "Bid should be greater than starting price.");
        }

        if (auction.getCurrentHighestBid() != null &&
                bidAmount.compareTo(auction.getCurrentHighestBid()) <= 0) {

            throw new RuntimeException(
                    "Bid should be greater than current highest bid.");
        }

    }

    @Override
    @Transactional(readOnly = true)
    public List<BidHistoryResponse> getAuctionBidHistory(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found."));

        List<Bid> bids = bidRepository.findByAuctionIdOrderByBidTimeDesc(auction.getId());

        return bids.stream()
                .map(this::mapToBidHistoryResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<BidHistoryResponse> getBuyerBids(Long buyerId) {

        User buyer = userRepository.findById(buyerId)
                .orElseThrow(() ->
                        new RuntimeException("Buyer not found."));

        List<Bid> bids = bidRepository.findByBuyerIdOrderByBidTimeDesc(buyer.getId());

        return bids.stream()
                .map(this::mapToBidHistoryResponse)
                .toList();
    }

    /**
     * Convert Bid Entity to BidHistoryResponse
     */
    private BidHistoryResponse mapToBidHistoryResponse(Bid bid) {

        return BidHistoryResponse.builder()
                .bidId(bid.getId())
                .buyerName(bid.getBuyer().getName())
                .bidAmount(bid.getBidAmount())
                .bidTime(bid.getBidTime())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public WinnerResponse getAuctionWinner(Long auctionId) {

        Auction auction = auctionRepository.findById(auctionId)
                .orElseThrow(() ->
                        new RuntimeException("Auction not found."));

        if (auction.getStatus() != AuctionStatus.COMPLETED) {

            return WinnerResponse.builder()
                    .auctionId(auction.getId())
                    .auctionCode(auction.getAuctionCode())
                    .cropName(auction.getAuctionRequest().getCrop().getCropName())
                    .farmerName(auction.getAuctionRequest().getCrop().getFarmer().getName())
                    .winnerName("Auction in progress")
                    .winningBid(auction.getCurrentHighestBid())
                    .auctionEndTime(auction.getEndTime())
                    .status(auction.getStatus())
                    .build();
        }

        return WinnerResponse.builder()
                .auctionId(auction.getId())
                .auctionCode(auction.getAuctionCode())
                .cropName(auction.getAuctionRequest().getCrop().getCropName())
                .farmerName(auction.getAuctionRequest().getCrop().getFarmer().getName())
                .winnerName(
                        auction.getHighestBidder() != null
                                ? auction.getHighestBidder().getName()
                                : "No Winner"
                )
                .winningBid(auction.getCurrentHighestBid())
                .auctionEndTime(auction.getEndTime())
                .status(auction.getStatus())
                .build();
    }
}