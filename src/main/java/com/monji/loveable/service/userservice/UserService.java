package com.monji.loveable.service.userservice;

import com.monji.loveable.entity.user.User;
import org.springframework.http.ResponseCookie;

import java.time.Duration;

public interface UserService {
    public boolean existsByUsername(String username);
    public boolean existsByEmail(String email);
    public boolean existsByPhone(String phone);
    public User findByUsername(String username);
    public User findByEmail(String email);
    public User findByPhone(String phone);
    public User save(User user);

    public User getCurrentLoggedInUser();

    public String getAccessToken(User user);

    public ResponseCookie setRefreshToken(User user);

    public ResponseCookie buildRefreshToken(String rawToken, Duration maxAge);
}
