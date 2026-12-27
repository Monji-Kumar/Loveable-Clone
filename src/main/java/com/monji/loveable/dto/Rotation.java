package com.monji.loveable.dto;

import com.monji.loveable.entity.user.User;

public record Rotation(
        User user,
        String rawToken
) {
}
