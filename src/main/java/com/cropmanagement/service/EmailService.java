package com.cropmanagement.service;

import com.cropmanagement.entity.Auction;

public interface EmailService {

    void sendAuctionCreatedEmails(Auction auction);

    void sendAuctionCompletedEmails(Auction auction);

}