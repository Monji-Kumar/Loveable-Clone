package com.monji.loveable.service.refreshtoken;

import com.monji.loveable.entity.user.User;

public interface RefreshTokenService {
    public String create(User user);

    public String hash(String rawToken);
}
