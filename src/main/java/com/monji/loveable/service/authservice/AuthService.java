package com.monji.loveable.service.authservice;

import com.monji.loveable.dto.*;

public interface AuthService {
    public SignUpResponseDto signUp(SignUpRequestDto dto);

    public UserDto getCurrentLoggedInUser();

    public LoginResponseDto login(LoginRequestDto dto);
}
