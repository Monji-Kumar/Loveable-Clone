package com.monji.loveable.service.userservice;

import com.monji.loveable.entity.user.User;
import com.monji.loveable.repository.refreshtoken.RefreshTokenRepository;
import com.monji.loveable.repository.user.UserRepository;
import com.monji.loveable.service.refreshtoken.RefreshTokenService;
import com.monji.loveable.util.AuthUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.stereotype.Service;

import java.net.http.HttpResponse;
import java.time.Duration;

@Service
@Slf4j
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;
    private AuthUtil authUtil;
    private RefreshTokenService refreshTokenService;

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByPhone(String phone) {
        return userRepository.existsByPhoneNumber(phone);
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User findByPhone(String phone) {
        return userRepository.findByPhoneNumber(phone);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public User getCurrentLoggedInUser() {
        Long userId = authUtil.getCurrentUserId();
        if(userId==null){
            throw new AuthenticationCredentialsNotFoundException("No user logged in");
        }

        return userRepository.findById(userId).orElse(null);
    }

    @Override
    public String getAccessToken(User user) {
        return authUtil.generateAccessToken(user);
    }

    @Override
    public ResponseCookie setRefreshToken(User user) {
        String rawRefreshToken = refreshTokenService.create(user);

        return ResponseCookie.from("refresh_token", rawRefreshToken)
                .httpOnly(true)
                .secure(true)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(Duration.ofDays(7))
                .build();

    }
}
