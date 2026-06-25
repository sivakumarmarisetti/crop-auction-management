package com.cropmanagement.dto;

import com.cropmanagement.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank
    private String name;

    @Email
    private String email;

    @Pattern(regexp = "^[0-9]{10}$")
    private String mobile;

    @Pattern(regexp = "^[0-9]{12}$")
    private String aadhaarNumber;

    @NotBlank
    private String password;

    private Role role;
}