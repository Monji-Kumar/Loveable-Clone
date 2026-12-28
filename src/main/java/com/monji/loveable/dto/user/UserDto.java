package com.monji.loveable.dto.user;

import com.monji.loveable.entity.user.User;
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

    private UserRole userRole;

    public UserDto(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.name = user.getName();
        this.email = user.getEmail();
        this.avatarUrl = user.getAvatarUrl();
        this.phoneNumber = user.getPhoneNumber();
        this.role = user.getRole();
        this.stripeCustomerId = user.getStripeCustomerId();
        this.createdAt = user.getCreatedAt();
        this.updatedAt = user.getUpdatedAt();
        this.deletedAt = user.getDeletedAt();
        this.userRole = user.getRole();
    }
}
