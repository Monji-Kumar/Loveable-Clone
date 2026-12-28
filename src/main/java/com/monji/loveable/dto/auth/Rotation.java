package com.monji.loveable.dto.auth;

import com.monji.loveable.entity.user.User;

public record Rotation(
        User user,
        String rawToken
) {
}
