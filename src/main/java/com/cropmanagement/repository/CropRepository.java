package com.cropmanagement.repository;

import com.cropmanagement.entity.Crop;
import com.cropmanagement.entity.CropStatus;
import com.cropmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CropRepository extends JpaRepository<Crop, Long> {

    List<Crop> findByFarmer(User farmer);

    List<Crop> findByStatus(CropStatus status);

    List<Crop> findByStatusAndCropNameContainingIgnoreCase(
            CropStatus status,
            String cropName);

    List<Crop> findByStatusAndCategoryContainingIgnoreCase(
            CropStatus status,
            String category);

    List<Crop> findByStatusAndFarmer_NameContainingIgnoreCase(
            CropStatus status,
            String farmerName);

    long countByFarmer(User farmer);

    long countByFarmerAndStatus(
            User farmer,
            CropStatus status);

    List<Crop> findTop5ByFarmerOrderByCreatedAtDesc(User farmer);

   // long countByActiveTrue();

}