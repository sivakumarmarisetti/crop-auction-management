package com.cropmanagement.dto;

import com.cropmanagement.entity.Role;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String token;

    private String name;

    private String email;

    private Role role;

    private String message;
}