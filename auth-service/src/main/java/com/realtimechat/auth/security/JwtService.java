package com.realtimechat.auth.security;

import com.realtimechat.auth.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private static final String CLAIM_TYPE = "typ";
    private static final String CLAIM_USERNAME = "username";
    private static final String CLAIM_ROLES = "roles";

    private final SecretKey key;
    private final Duration accessTtl;
    private final Duration refreshTtl;

    public JwtService(JwtProperties properties) {
        this.key = Keys.hmacShaKeyFor(properties.secret().getBytes());
        this.accessTtl = Duration.ofMinutes(properties.accessTtlMinutes());
        this.refreshTtl = Duration.ofDays(properties.refreshTtlDays());
    }

    public TokenPair generateTokenPair(Long userId, String username) {
        return new TokenPair(
                generateToken(userId, username, TYPE_ACCESS, accessTtl),
                generateToken(userId, username, TYPE_REFRESH, refreshTtl)
        );
    }

    public String generateToken(Long userId, String username, String type, Duration ttl) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(String.valueOf(userId))
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_TYPE, type)
                .claim(CLAIM_ROLES, List.of("USER"))
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
    }

    public Claims parseAndValidate(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Claims parseValidAccessToken(String token) {
        Claims claims = parseAndValidate(token);

        if (!TYPE_ACCESS.equals(claims.get(CLAIM_TYPE, String.class))) {
            throw new JwtException("Not an access token");
        }

        return claims;
    }

    public Claims parseValidRefreshToken(String token) {
        Claims claims = parseAndValidate(token);

        if (!TYPE_REFRESH.equals(claims.get(CLAIM_TYPE, String.class))) {
            throw new JwtException("Not a refresh token");
        }

        return claims;
    }

    public long getAccessTtlSeconds() {
        return accessTtl.toSeconds();
    }

    public record TokenPair(String accessToken, String refreshToken) {
    }
}
