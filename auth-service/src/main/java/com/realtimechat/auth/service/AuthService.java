package com.realtimechat.auth.service;

import com.realtimechat.auth.dto.*;
import com.realtimechat.auth.entity.User;
import com.realtimechat.auth.exception.DuplicateResourceException;
import com.realtimechat.auth.exception.InvalidCredentialsException;
import com.realtimechat.auth.exception.InvalidTokenException;
import com.realtimechat.auth.exception.NotFoundException;
import com.realtimechat.auth.repository.UserRepository;
import com.realtimechat.auth.security.JwtService;
import io.jsonwebtoken.Claims;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            JwtService jwtService,
            BCryptPasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("Email is already registered");
        }

        User user = new User(
                request.username(),
                request.email(),
                passwordEncoder.encode(request.password()),
                request.displayName()
        );

        user = userRepository.save(user);

        return buildAuthResponse(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.usernameOrEmail())
                .or(() -> userRepository.findByEmail(request.usernameOrEmail()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid credentials"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid credentials");
        }

        return buildAuthResponse(user);
    }

    public AuthResponse refresh(RefreshRequest request) {
        Claims claims;

        try {
            claims = jwtService.parseValidRefreshToken(request.refreshToken());
        } catch (io.jsonwebtoken.JwtException ex) {
            throw new InvalidTokenException("Invalid or expired refresh token", ex);
        }

        Long userId = Long.valueOf(claims.getSubject());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return buildAuthResponse(user);
    }

    public UserResponse me(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        return toResponse(user);
    }

    public Long resolveUserId(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new InvalidTokenException("Missing Bearer token");
        }

        String token = authorizationHeader.substring(7);
        Claims claims;

        try {
            claims = jwtService.parseValidAccessToken(token);
        } catch (io.jsonwebtoken.JwtException ex) {
            throw new InvalidTokenException("Invalid or expired access token", ex);
        }

        return Long.valueOf(claims.getSubject());
    }

    private AuthResponse buildAuthResponse(User user) {
        JwtService.TokenPair pair =
                jwtService.generateTokenPair(user.getId(), user.getUsername());

        return new AuthResponse(
                pair.accessToken(),
                pair.refreshToken(),
                "Bearer",
                jwtService.getAccessTtlSeconds(),
                toResponse(user)
        );
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getCreatedAt()
        );
    }
}
