package com.monji.loveable.dto;

import org.springframework.http.ResponseCookie;

public record AuthResult(
        String accessToken,
        ResponseCookie refreshCookie
) {
}
