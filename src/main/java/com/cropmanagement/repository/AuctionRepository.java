package com.cropmanagement.repository;

import com.cropmanagement.entity.Auction;
import com.cropmanagement.entity.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuctionRepository extends JpaRepository<Auction, Long> {

    boolean existsByAuctionCode(String auctionCode);

        List<Auction> findByActiveTrue();

        Optional<Auction> findByStatus(AuctionStatus status);

    long count();


}