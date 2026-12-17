package com.quickchaat.userservice.service.impl;

import com.quickchaat.common.common.ApiException;
import com.quickchaat.userservice.constants.Role;
import com.quickchaat.userservice.dto.Dtos.*;
import com.quickchaat.userservice.mapper.UserMapper;
import com.quickchaat.userservice.model.RefreshToken;
import com.quickchaat.userservice.model.Users;
import com.quickchaat.userservice.repo.RefreshTokenRepository;
import com.quickchaat.userservice.repo.UserRepository;
import com.quickchaat.userservice.security.JwtService;
import com.quickchaat.userservice.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.security.SecureRandom;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.client.RestClient;

@Service
@Slf4j
public class AuthServiceImpl implements AuthService {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private RestClient.Builder restClientBuilder;

    @Value("${quickchaat.notification.email-url:http://localhost:8088/internal/notifications/email}")
    private String notificationEmailUrl;

    @Value("${quickchaat.jwt.refresh-days}")
    private long refreshDays;

    @Override
    @Transactional
    public void register(RegisterRequest request) {

        if (request.role() == Role.ADMIN)
            throw ApiException.forbidden("Cannot self-register as admin");

        if (userRepository.existsByEmailIgnoreCase(request.email()))
            throw ApiException.conflict("Email already registered");

        String email = request.email().trim().toLowerCase();
        try {
            String pending = objectMapper.writeValueAsString(request);
            String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));
            redisTemplate.opsForValue().set("registration:data:" + email, pending, Duration.ofMinutes(10));
            redisTemplate.opsForValue().set("registration:otp:" + email, otp, Duration.ofMinutes(10));

            restClientBuilder.build().post().uri(notificationEmailUrl)// defaults to notification-service
                    .body(java.util.Map.of("to", email,
                            "subject", "QuickChaat registration code",
                            "body", "Your QuickChaat verification code is " + otp + ". It expires in 10 minutes."))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
//            If notification-service is down or returns an error
//            execution jumps to here executes wiping both redis-keys out before you can inspect them.
            redisTemplate.delete(java.util.List.of("registration:data:" + email,
                    "registration:otp:" + email));
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to send verification email");
        }
    }

    @Override
    @Transactional
    public AuthResponse verifyRegistration(VerifyRegistrationRequest request) {
        String email = request.email().trim().toLowerCase();
        String expected = redisTemplate.opsForValue().get("registration:otp:" + email);
        if (expected == null || !expected.equals(request.otp()))
            throw ApiException.badRequest("Invalid or expired verification code");
        String pending = redisTemplate.opsForValue().get("registration:data:" + email);
        if (pending == null)
            throw ApiException.badRequest("Registration expired; please register again");
        try {
            RegisterRequest registration = objectMapper.readValue(pending, RegisterRequest.class);
            if (userRepository.existsByEmailIgnoreCase(email))
                throw ApiException.conflict("Email already registered");
            Users user = userMapper.toEntity(registration);
            user.setEmail(email);
            user.setPasswordHash(encoder.encode(registration.password()));
            Users saved = userRepository.save(user);

            redisTemplate.delete(java.util.List.of("registration:data:" + email,
                    "registration:otp:" + email));

            return issue(saved);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Could not complete registration", e);
        }
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Users user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (user.getPasswordHash() == null || !encoder.matches(request.password(), user.getPasswordHash()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");

        if (!user.isActive())
            throw ApiException.forbidden("Account deactivated");

        return issue(user);
    }

    @Override
    @Transactional
    public AuthResponse refresh(String token) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));

        if (refreshToken.isRevoked() || refreshToken.getExpiresAt().isBefore(Instant.now()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Refresh token expired");

        refreshToken.setRevoked(true);//revoked

        Users user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isActive())
            throw ApiException.forbidden("Account deactivated");

        return issue(user);
    }

    @Override
    @Transactional
    public void logout(String token) {
        refreshTokenRepository.findByToken(token)
                .ifPresent(refreshToken -> refreshToken.setRevoked(true));
    }

    @Override
    public void forgotPassword(String email) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();

            redisTemplate.opsForValue()
                    .set("pwd-reset:" + token,
                            String.valueOf(user.getId()),
                            Duration.ofMinutes(30)
                    );

            // Phase 2: publish PasswordResetRequested -> Notification Service sends the email.
            log.info("DEV ONLY - password reset token for {}: {}", email, token);
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String id = redisTemplate.opsForValue().getAndDelete("pwd-reset:" + request.token());

        if (id == null)
            throw ApiException.badRequest("Invalid or expired token");

        Users user = userRepository.findById(Long.valueOf(id))
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPasswordHash(encoder.encode(request.newPassword()));

        refreshTokenRepository.revokeAllForUser(user.getId());
    }

    private AuthResponse issue(Users user) {

        RefreshToken token = new RefreshToken();
        token.setToken(UUID.randomUUID().toString());
        token.setUserId(user.getId());
        token.setExpiresAt(Instant.now()
                .plus(Duration.ofDays(refreshDays))
        );

        refreshTokenRepository.save(token);

        String accessToken = jwtService.generate(user.getId(), user.getEmail(), user.getRole().name());

        return userMapper.toAuthResponse(accessToken, token.getToken(), user);
    }
}
