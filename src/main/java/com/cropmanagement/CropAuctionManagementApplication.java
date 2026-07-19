package com.cropmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CropAuctionManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(CropAuctionManagementApplication.class, args);
	}

}
