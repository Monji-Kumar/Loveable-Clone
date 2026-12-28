package com.monji.loveable.dto.auth;

import org.springframework.http.ResponseCookie;

public record AuthResult(
        String accessToken,
        ResponseCookie refreshCookie
) {
}
