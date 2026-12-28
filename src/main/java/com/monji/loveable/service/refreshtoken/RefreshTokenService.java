package com.monji.loveable.service.refreshtoken;

import com.monji.loveable.dto.auth.Rotation;
import com.monji.loveable.entity.user.User;

public interface RefreshTokenService {
    public String create(User user);

    public String hash(String rawToken);

    Rotation rotate(String rawToken);
    void revoke(String rawToken);
}
