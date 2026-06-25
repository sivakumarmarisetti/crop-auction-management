package com.cropmanagement.entity;

import com.cropmanagement.entity.CropStatus;
import com.cropmanagement.entity.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "crops")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Crop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cropName;

    private String category;

    private Double quantity;

    private Double expectedPrice;

    private LocalDate harvestDate;

    private String description;

    @Enumerated(EnumType.STRING)
    private CropStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "farmer_id", nullable = false)
    private User farmer;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}