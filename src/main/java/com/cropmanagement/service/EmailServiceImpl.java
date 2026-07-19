package com.cropmanagement.service;

import com.cropmanagement.entity.*;
import com.cropmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final UserRepository userRepository;

    @Override
    public void sendAuctionCreatedEmails(Auction auction) {

        User farmer = auction.getAuctionRequest().getFarmer();

        Crop crop = auction.getAuctionRequest().getCrop();

        sendMail(
                farmer.getEmail(),
                "Auction Scheduled Successfully",
                """
Hello %s,

Your crop has been scheduled for auction.

Auction Code : %s
Crop : %s
Category : %s
Quantity : %.2f Kg

Starting Price : ₹%s

Auction Starts : %s
Auction Ends : %s

Thank you,
Crop Auction Management System
"""
                        .formatted(
                                farmer.getName(),
                                auction.getAuctionCode(),
                                crop.getCropName(),
                                crop.getCategory(),
                                crop.getQuantity(),
                                auction.getStartingPrice(),
                                auction.getStartTime(),
                                auction.getEndTime()
                        )
        );

        List<User> buyers =
                userRepository.findByRoleAndStatus(
                        Role.BUYER,
                        UserStatus.ACTIVE);

        for (User buyer : buyers) {

            sendMail(
                    buyer.getEmail(),
                    "New Crop Available For Auction",
                    """
Hello %s,

A new crop is available for auction.

Crop : %s
Farmer : %s
Quantity : %.2f Kg

Starting Price : ₹%s

Auction Starts : %s
Auction Ends : %s

Login to place your bid.

Crop Auction Management System
"""
                            .formatted(
                                    buyer.getName(),
                                    crop.getCropName(),
                                    farmer.getName(),
                                    crop.getQuantity(),
                                    auction.getStartingPrice(),
                                    auction.getStartTime(),
                                    auction.getEndTime()
                            )
            );

        }

    }

    @Override
    public void sendAuctionCompletedEmails(Auction auction) {

        User farmer = auction.getAuctionRequest().getFarmer();

        User winner = auction.getHighestBidder();

        Crop crop = auction.getAuctionRequest().getCrop();

        sendMail(
                farmer.getEmail(),
                "Auction Completed",
                """
Hello %s,

Your auction has been completed.

Crop : %s

Winner : %s

Winning Price : ₹%s

Thank you.
"""
                        .formatted(
                                farmer.getName(),
                                crop.getCropName(),
                                winner != null ? winner.getName() : "No Winner",
                                auction.getCurrentHighestBid()
                        )
        );

        if (winner != null) {

            sendMail(
                    winner.getEmail(),
                    "Congratulations! You Won the Auction",
                    """
Congratulations %s,

You won the auction.

Crop : %s

Farmer : %s

Winning Price : ₹%s

Please contact the farmer.

Thank you.
"""
                            .formatted(
                                    winner.getName(),
                                    crop.getCropName(),
                                    farmer.getName(),
                                    auction.getCurrentHighestBid()
                            )
            );

        }

    }

    private void sendMail(
            String to,
            String subject,
            String body) {

        try {

            SimpleMailMessage message =
                    new SimpleMailMessage();

            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);

            mailSender.send(message);

        } catch (Exception ex) {
            log.error("Unable to send mail to {}", to, ex);
        }

    }

}