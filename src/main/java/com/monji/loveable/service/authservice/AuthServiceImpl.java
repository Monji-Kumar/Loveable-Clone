package com.monji.loveable.service.authservice;

import com.monji.loveable.dto.auth.*;
import com.monji.loveable.dto.user.UserDto;
import com.monji.loveable.entity.user.User;
import com.monji.loveable.enums.UserRole;
import com.monji.loveable.error.exceptions.ResourceAlreadyExistsException;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.service.refreshtoken.RefreshTokenService;
import com.monji.loveable.service.userservice.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@Slf4j
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;

    @Override
    public SignUpResponseDto signUp(SignUpRequestDto dto) {
        //validations
        if(userService.existsByUsername(dto.getUsername())) {
            throw new ResourceAlreadyExistsException("Username is already in use");
        }
        if(userService.existsByEmail(dto.getEmail().toLowerCase())) {
            throw new ResourceAlreadyExistsException("Email is already in use");
        }
        if(userService.existsByPhone(dto.getPhoneNumber())) {
            throw new ResourceAlreadyExistsException("Phone number is already in use");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail().toLowerCase())
                .phoneNumber(dto.getPhoneNumber())
                .name(dto.getName())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .role(UserRole.USER)
                .isActive(true)
                .build();

        user = userService.save(user);
        return SignUpResponseDto.builder()
                                    .userId(user.getId())
                                    .email(user.getEmail())
                                    .phoneNumber(user.getPhoneNumber())
                                    .userName(user.getUsername())
                                    .build();
    }

    @Override
    public UserDto getCurrentLoggedInUser() {
        User user = userService.getCurrentLoggedInUser();

        if(user == null) {
            throw new ResourceNotFoundException("User not found", "");
        }

        return UserDto.builder()
                .name(user.getName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .id(user.getId())
                .avatarUrl(user.getAvatarUrl())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .deletedAt(user.getDeletedAt())
                .isActive(user.isActive())
                .username(user.getUsername())
                .stripeCustomerId(user.getStripeCustomerId())
                .build();
    }

    @Override
    public AuthResult login(LoginRequestDto dto) {
        User user = userService.findByEmail(dto.getUsername().toLowerCase());
        if(user == null) {
            user = userService.findByUsername(dto.getUsername());

        }

        if(user == null || !user.isEnabled() || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid Credentials");
        }
        return new AuthResult(userService.getAccessToken(user), userService.setRefreshToken(user));
    }

    @Override
    public AuthResult refresh(String refreshToken) {
        Rotation rotation = refreshTokenService.rotate(refreshToken);
        return new AuthResult(userService.getAccessToken(rotation.user()), userService.buildRefreshToken(rotation.rawToken(), Duration.ofDays(7)));
    }

    @Override
    public ResponseCookie logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
        return userService.buildRefreshToken("", Duration.ZERO);
    }
}
