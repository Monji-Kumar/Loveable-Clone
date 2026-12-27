package com.monji.loveable.util;

import com.monji.loveable.config.security.JwtUserPrincipal;
import com.monji.loveable.entity.user.User;
import com.monji.loveable.repository.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthUtil {

    @Value("${jwt.secret-key}")
    private String jwtSecretKey;

    private final UserRepository userRepository;

    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(jwtSecretKey.getBytes());
    }

    public String generateAccessToken(User user) {
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId().toString())
                .claim("role", user.getRole())
                .claim("tokenVersion", user.getTokenVersion().toString())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600 * 1000))
                .signWith(getSecretKey())
                .compact();
    }

    public JwtUserPrincipal verifyAccessToken(String accessToken) {
        Claims claims = Jwts.parser()
                .verifyWith(getSecretKey())
                .build().parseSignedClaims(accessToken).getPayload();

        Long userId = Long.valueOf(claims.get("userId", String.class));
        Long tokenVersion = Long.parseLong(claims.get("tokenVersion", String.class));
        if(!userRepository.existsByIdAndTokenVersion(userId, tokenVersion)) {
            throw new BadCredentialsException("Token has been revoked");
        }
        String userName = claims.getSubject();
        String role = claims.get("role", String.class);
        List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
        return new JwtUserPrincipal(userId, userName, authorities);
    }

    //Get Current Logged In User ID from JWT
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication==null || !(authentication.getPrincipal() instanceof JwtUserPrincipal userPrincipal)){
            throw new AuthenticationCredentialsNotFoundException("USER NOT AUTHENTICATED");
        }

        return userPrincipal.userId();
    }
}
