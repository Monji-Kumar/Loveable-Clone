package com.monji.loveable.controller;

import com.monji.loveable.dto.*;
import com.monji.loveable.service.authservice.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.http.HttpResponse;

@RestController
@RequestMapping(value = "/api/auth")
@Slf4j
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "sign-up")
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpRequestDto dto) {
        SignUpResponseDto signUpResponseDto = authService.signUp(dto);
        return ResponseEntity.ok(signUpResponseDto);
    }

    @GetMapping(value = "get-current-user")
    public ResponseEntity<?> getCurrentLoggedInUser() {
        return ResponseEntity.ok(authService.getCurrentLoggedInUser());
    }

    @PostMapping(value = "login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto dto) {
        AuthResult result = authService.login(dto);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .body(new LoginResponseDto(result.accessToken()));
    }

    @PostMapping(value = "logout")
    public ResponseEntity<?> logout(@CookieValue(name = "refresh_token", required = false) String refreshToken) {
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, authService.logout(refreshToken).toString()).body("Logged out successful");
    }

    @PostMapping(value = "refresh")
    public ResponseEntity<?> refresh(@CookieValue(name = "refresh_token", required = false) String refreshToken) {
        AuthResult result = authService.refresh(refreshToken);
        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, result.refreshCookie().toString())
                .body(new LoginResponseDto(result.accessToken()));
    }
}
