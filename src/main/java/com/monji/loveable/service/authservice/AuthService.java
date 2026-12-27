package com.monji.loveable.service.authservice;

import com.monji.loveable.dto.*;
import org.springframework.http.ResponseCookie;

public interface AuthService {
    public SignUpResponseDto signUp(SignUpRequestDto dto);

    public UserDto getCurrentLoggedInUser();

    public AuthResult login(LoginRequestDto dto);

    ResponseCookie logout(String refreshToken);

    public AuthResult refresh(String rawToken);
}
