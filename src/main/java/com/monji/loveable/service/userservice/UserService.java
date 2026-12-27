package com.monji.loveable.service.userservice;

import com.monji.loveable.entity.user.User;
import org.springframework.http.ResponseCookie;

public interface UserService {
    public boolean existsByUsername(String username);
    public boolean existsByEmail(String email);
    public boolean existsByPhone(String phone);
    public User findByUsername(String username);
    public User findByEmail(String email);
    public User findByPhone(String phone);
    public User save(User user);

    public User getCurrentLoggedInUser();

    String getAccessToken(User user);

    ResponseCookie setRefreshToken(User user);
}
