package com.monji.loveable.service.refreshtoken;

import com.monji.loveable.dto.auth.Rotation;
import com.monji.loveable.entity.user.RefreshToken;
import com.monji.loveable.entity.user.User;
import com.monji.loveable.repository.refreshtoken.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@Slf4j
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private final RefreshTokenRepository refreshTokenRepository;

    @Override
    public String create(User user) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        refreshTokenRepository.save(RefreshToken.builder().tokenHash(hash(rawToken))
                        .user(user)
                        .expiresAt(Instant.now().plus(Duration.ofDays(7)))
                        .build());

        return rawToken;
    }

    @Override
    public String hash(String rawToken) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    @Override
    @Transactional
    public Rotation rotate(String rawToken) {
        if(rawToken == null ||  rawToken.isBlank()) {
            throw new BadCredentialsException("Refresh token missing");
        }
        RefreshToken current = refreshTokenRepository.findByTokenHashForUpdate(hash(rawToken))
                .orElseThrow(() -> new BadCredentialsException("Invalid Refresh Token"));

        if(current.getRevokedAt() != null || current.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired or revoked");
        }

        User user = current.getUser();
        if(!user.isEnabled()) {
            throw new BadCredentialsException("User is disabled");
        }

        String rawTokenHash = create(user);
        RefreshToken replacement = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new IllegalStateException("Replacement refresh token was not persisted"));

        current.setRevokedAt(Instant.now());
        current.setReplacedBy(replacement);

        return new Rotation(user, rawTokenHash);
    }

    @Override
    @Transactional
    public void revoke(String rawToken) {
        if(rawToken == null) {
            return;
        }

        refreshTokenRepository.findByTokenHashForUpdate(hash(rawToken))
                .filter(token -> token.getRevokedAt() == null)
                .ifPresent(token -> {
                    token.setRevokedAt(Instant.now());
                    User user = token.getUser();
                    user.setTokenVersion(user.getTokenVersion() + 1);
                    }
                );
    }
}
