package com.cropmanagement.repository;
import com.cropmanagement.entity.Auction;
import com.cropmanagement.entity.AuctionStatus;
import com.cropmanagement.entity.Bid;
import com.cropmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BidRepository extends JpaRepository<Bid, Long> {

    /**
     * Get all bids for an auction.
     */
    List<Bid> findByAuctionOrderByBidAmountDesc(Auction auction);

    /**
     * Get bid history of an auction.
     */
    List<Bid> findByAuctionIdOrderByBidTimeDesc(Long auctionId);

    /**
     * Get all bids placed by a buyer.
     */
    List<Bid> findByBuyerIdOrderByBidTimeDesc(Long buyerId);

    /**
     * Check whether buyer already placed a bid.
     */
    boolean existsByAuctionAndBuyer(Auction auction, User buyer);

    /**
     * Highest bid of an auction.
     */
    Bid findTopByAuctionOrderByBidAmountDesc(Auction auction);

    long countByBuyer(User buyer);

    List<Bid> findTop5ByBuyerOrderByBidTimeDesc(User buyer);

    long countDistinctAuctionByBuyer(User buyer);

    long countByBuyerAndAuctionStatus(User buyer, AuctionStatus status);

    @Query("""
SELECT COUNT(DISTINCT b.auction.id)
FROM Bid b
WHERE b.buyer = :buyer
""")
    long countDistinctAuctions(@Param("buyer") User buyer);


    @Query("""
SELECT COUNT(a)
FROM Auction a
WHERE a.highestBidder = :buyer
AND a.status = com.cropmanagement.entity.AuctionStatus.COMPLETED
""")
    long countWonAuctions(@Param("buyer") User buyer);

}
