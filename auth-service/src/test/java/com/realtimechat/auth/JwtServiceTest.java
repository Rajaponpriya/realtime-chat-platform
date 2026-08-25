package com.realtimechat.auth;

import com.realtimechat.auth.config.JwtProperties;
import com.realtimechat.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(new JwtProperties(
                "test-secret-key-that-is-at-least-32-bytes-long!!",
                15, 7));
    }

    @Test
    void tokenPairRoundTrip() {
        JwtService.TokenPair pair = jwtService.generateTokenPair(42L, "alice");

        Claims access = jwtService.parseValidAccessToken(pair.accessToken());

        assertEquals("42", access.getSubject());
        assertEquals("alice", access.get("username", String.class));
        assertEquals(JwtService.TYPE_ACCESS, access.get("typ", String.class));

        Claims refresh = jwtService.parseValidRefreshToken(pair.refreshToken());

        assertEquals(JwtService.TYPE_REFRESH, refresh.get("typ", String.class));
    }

    @Test
    void accessTokenRejectedAsRefresh() {
        JwtService.TokenPair pair = jwtService.generateTokenPair(1L, "bob");

        assertThrows(JwtException.class,
                () -> jwtService.parseValidRefreshToken(pair.accessToken()));
    }

    @Test
    void tamperedTokenRejected() {
        String token = jwtService.generateToken(1L, "eve", "access", java.time.Duration.ofMinutes(5));
        String tampered = token.substring(0, token.length() - 4) + "AAAA";

        assertThrows(JwtException.class, () -> jwtService.parseAndValidate(tampered));
    }

    @Test
    void expiredTokenRejected() {
        String expired = jwtService.generateToken(
                1L, "carol", "access", java.time.Duration.ofSeconds(-10));

        assertThrows(io.jsonwebtoken.ExpiredJwtException.class,
                () -> jwtService.parseAndValidate(expired));
    }

    @Test
    void shortSecretRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new JwtProperties("too-short", 15, 7));
    }
}
