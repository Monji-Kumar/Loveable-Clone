package com.monji.loveable.controller;

import com.monji.loveable.dto.LoginRequestDto;
import com.monji.loveable.dto.SignUpRequestDto;
import com.monji.loveable.dto.SignUpResponseDto;
import com.monji.loveable.service.authservice.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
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
        return ResponseEntity.ok(authService.login(dto));
    }
}
