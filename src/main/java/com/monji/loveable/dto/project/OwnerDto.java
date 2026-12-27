package com.monji.loveable.dto.project;

import com.monji.loveable.entity.user.User;

public record OwnerDto(
        Long id,
        String name,
        String avatarUrl
) {
    public static OwnerDto from(User user) {
        return new OwnerDto(user.getId(), user.getName(), user.getAvatarUrl());
    }
}
