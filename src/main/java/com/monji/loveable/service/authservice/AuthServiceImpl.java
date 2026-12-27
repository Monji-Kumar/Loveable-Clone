package com.monji.loveable.service.authservice;

import com.monji.loveable.dto.*;
import com.monji.loveable.entity.user.User;
import com.monji.loveable.enums.UserRole;
import com.monji.loveable.error.exceptions.ResourceAlreadyExistsException;
import com.monji.loveable.error.exceptions.ResourceNotFoundException;
import com.monji.loveable.service.userservice.UserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@AllArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public SignUpResponseDto signUp(SignUpRequestDto dto) {
        //validations
        if(userService.existsByUsername(dto.getUsername())) {
            throw new ResourceAlreadyExistsException("Username is already in use");
        }
        if(userService.existsByEmail(dto.getEmail())) {
            throw new ResourceAlreadyExistsException("Email is already in use");
        }
        if(userService.existsByPhone(dto.getPhoneNumber())) {
            throw new ResourceAlreadyExistsException("Phone number is already in use");
        }

        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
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
    public LoginResponseDto login(LoginRequestDto dto) {
        if(!userService.existsByUsername(dto.getUsername()) && !userService.existsByEmail(dto.getUsername())) {
            throw new ResourceNotFoundException("Username not found", null);
        }
        User user = userService.findByEmail(dto.getUsername());
        if(user == null) {
            user = userService.findByUsername(dto.getUsername());

        }

        if(user == null || !user.isEnabled() || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid Credentials");
        }
        String accessToken = userService.getAccessToken(user);
        userService.setRefreshToken(user);
        return new LoginResponseDto(accessToken);
    }
}
