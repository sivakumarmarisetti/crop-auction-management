package com.cropmanagement.config;

import com.cropmanagement.entity.Role;
import com.cropmanagement.entity.User;
import com.cropmanagement.entity.UserStatus;
import com.cropmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        if (!userRepository.existsByEmail(
                "admin@cropauction.com")) {

            User admin = User.builder()
                    .name("System Admin")
                    .email("admin@cropauction.com")
                    .mobile("9999999999")
                    .aadhaarNumber("111122223333")
                    .password(
                            passwordEncoder.encode("Admin@123"))
                    .role(Role.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .build();

            userRepository.save(admin);

            System.out.println(
                    "Admin User Created Successfully");
        }
    }
}