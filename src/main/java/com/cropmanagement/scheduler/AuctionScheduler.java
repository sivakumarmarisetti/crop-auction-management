package com.cropmanagement.scheduler;

import com.cropmanagement.dto.AuctionCompletedEvent;
import com.cropmanagement.entity.Auction;
import com.cropmanagement.entity.AuctionStatus;
import com.cropmanagement.entity.Bid;
import com.cropmanagement.entity.CropStatus;
import com.cropmanagement.repository.AuctionRepository;
import com.cropmanagement.repository.BidRepository;
import com.cropmanagement.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuctionScheduler {

    private final AuctionRepository auctionRepository;
    private final BidRepository bidRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final EmailService emailService;

    @Scheduled(fixedRateString = "${auction.scheduler.rate}")
    @Transactional
    public void activateAuctions() {

        LocalDateTime now = LocalDateTime.now();

        List<Auction> auctions =
                auctionRepository.findByStatusAndActiveTrue(
                        AuctionStatus.SCHEDULED);

        for (Auction auction : auctions) {

            if (!auction.getStartTime().isAfter(now)) {

                auction.setStatus(AuctionStatus.ACTIVE);

                auctionRepository.save(auction);


                log.info("Auction {} activated at {}",
                        auction.getAuctionCode(),
                        now);
            }
        }
    }

    @Scheduled(fixedRateString = "${auction.scheduler.rate}")
    @Transactional
    public void completeAuctions() {

        LocalDateTime now = LocalDateTime.now();

        List<Auction> auctions =
                auctionRepository.findByStatusAndActiveTrue(
                        AuctionStatus.ACTIVE);

        for (Auction auction : auctions) {

            if (!auction.getEndTime().isAfter(now)) {

                Bid highestBid =
                        bidRepository.findTopByAuctionOrderByBidAmountDesc(auction);

                if (highestBid != null) {

                    auction.setHighestBidder(highestBid.getBuyer());
                    auction.setCurrentHighestBid(highestBid.getBidAmount());

                    if (auction.getAuctionRequest() != null &&
                            auction.getAuctionRequest().getCrop() != null) {

                        auction.getAuctionRequest()
                                .getCrop()
                                .setStatus(CropStatus.SOLD);
                    }

                }

                auction.setStatus(AuctionStatus.COMPLETED);


                auctionRepository.save(auction);
                emailService.sendAuctionCompletedEmails(auction);
                log.info("Auction {} completed at {}",
                        auction.getAuctionCode(),
                        now);

                AuctionCompletedEvent event = AuctionCompletedEvent.builder()
                        .auctionId(auction.getId())
                        .auctionCode(auction.getAuctionCode())
                        .winnerName(
                                auction.getHighestBidder() != null
                                        ? auction.getHighestBidder().getName()
                                        : "No Winner"
                        )
                        .winningBid(auction.getCurrentHighestBid())
                        .status(auction.getStatus())
                        .message("Auction completed successfully.")
                        .build();

                messagingTemplate.convertAndSend(
                        "/topic/auction/" + auction.getId(),
                        event
                );
            }
        }
    }
}