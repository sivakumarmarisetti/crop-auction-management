package com.cropmanagement.repository;

import com.cropmanagement.entity.Auction;
import com.cropmanagement.entity.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuctionRepository extends JpaRepository<Auction, Long> {

    Optional<Auction> findByAuctionCode(String auctionCode);

    boolean existsByAuctionRequestId(Long auctionRequestId);

    List<Auction> findByActiveTrue();

    List<Auction> findByStatus(AuctionStatus status);

    List<Auction> findByStatusAndActiveTrue(AuctionStatus status);

    Optional<Auction> findByIdAndActiveTrue(Long id);

    long countByActiveTrue();

    long countByStatusAndActiveTrue(AuctionStatus status);

    List<Auction> findTop5ByActiveTrueOrderByCreatedAtDesc();

    List<Auction> findTop5ByStatusOrderByEndTimeDesc(AuctionStatus status);

    List<Auction> findByStatusAndActiveTrueOrderByEndTimeAsc(AuctionStatus status);


}