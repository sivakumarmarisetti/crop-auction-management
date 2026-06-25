package com.cropmanagement.dto;

import com.cropmanagement.entity.Role;
import com.cropmanagement.entity.UserStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {

    private Long id;

    private String name;

    private String email;

    private String mobile;

    private String aadhaarNumber;

    private Role role;

    private UserStatus status;
}