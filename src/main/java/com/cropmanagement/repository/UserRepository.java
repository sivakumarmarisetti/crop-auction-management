package com.cropmanagement.repository;

import com.cropmanagement.entity.Role;
import com.cropmanagement.entity.User;
import com.cropmanagement.entity.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByAadhaarNumber(String aadhaarNumber);

    boolean existsByMobile(String mobile);

    List<User> findByStatus(UserStatus status);

    long countByStatus(UserStatus status);

    long countByRole(Role role);

    List<User> findByRoleAndStatus(Role role, UserStatus status);

}