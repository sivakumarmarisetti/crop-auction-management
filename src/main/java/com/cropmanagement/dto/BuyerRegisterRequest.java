package com.cropmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class BuyerRegisterRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @NotBlank(message = "Company Name is required")
    private String companyName;

    @Email
    @NotBlank
    private String email;

    @Pattern(regexp = "^[0-9]{10}$")
    private String mobile;

    @Pattern(regexp = "^[0-9]{12}$")
    private String aadhaarNumber;

    @NotBlank
    private String password;
}