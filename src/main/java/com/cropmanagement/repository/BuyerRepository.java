package com.cropmanagement.repository;

import com.cropmanagement.entity.Buyer;
import com.cropmanagement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BuyerRepository
        extends JpaRepository<Buyer, Long> {
}
