package com.monji.loveable.dto;

import com.monji.loveable.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserDto {
    private Long id;

    private String username;

    private String name;

    private String email;

    private String avatarUrl;

    private String phoneNumber;

    private UserRole role;

    private boolean isActive;

    private String stripeCustomerId;

    private Instant createdAt;

    private Instant updatedAt;

    private Instant deletedAt;
}
