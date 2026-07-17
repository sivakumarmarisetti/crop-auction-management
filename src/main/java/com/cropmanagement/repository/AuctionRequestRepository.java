package com.cropmanagement.repository;

import com.cropmanagement.entity.AuctionRequest;
import com.cropmanagement.entity.AuctionRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AuctionRequestRepository extends JpaRepository<AuctionRequest, Long> {

    List<AuctionRequest> findByFarmerId(Long farmerId);

    List<AuctionRequest> findByFarmerIdOrderByRequestedAtDesc(Long farmerId);

    List<AuctionRequest> findByStatus(AuctionRequestStatus status);

    Optional<AuctionRequest> findFirstByCropIdAndStatusIn(
            Long cropId,
            List<AuctionRequestStatus> statuses
    );

    List<AuctionRequest> findByAuctionIdOrderByLotNumber(Long auctionId);

    List<AuctionRequest> findByAuctionIsNullAndStatus(
            AuctionRequestStatus status);

    List<AuctionRequest> findAllByIdIn(List<Long> ids);

    Optional<AuctionRequest> findTopByAuctionIdOrderByLotNumberDesc(Long auctionId);

    long countByFarmerIdAndStatus(
            Long farmerId,
            AuctionRequestStatus status);

    long countByStatus(AuctionRequestStatus status);



}