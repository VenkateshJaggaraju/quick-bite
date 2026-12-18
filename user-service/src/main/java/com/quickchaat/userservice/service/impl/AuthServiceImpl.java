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

import java.util.List;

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
    private StringRedisTemplate redis;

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

            redis.opsForValue().set("registration:data:" + email, pending, Duration.ofMinutes(10));
            redis.opsForValue().set("registration:otp:" + email, otp, Duration.ofMinutes(10));

            restClientBuilder.build().post().uri(notificationEmailUrl)// defaults to notification-service
                    .body(java.util.Map.of("to", email,
                            "subject", "QuickChaat registration code",
                            "body", "Your QuickChaat verification code is " + otp + ". It expires in 10 minutes."))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
//            If notification-service is down or returns an error
//            execution jumps to here executes wiping both redis-keys out before you can inspect them.
            redis.delete(java.util.List.of("registration:data:" + email,
                    "registration:otp:" + email));

            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to send verification email");
        }
    }

    @Override
    @Transactional
    public AuthResponse verifyRegistration(VerifyRegistrationRequest request) {
        String email = request.email().trim().toLowerCase();

        String expected = redis.opsForValue().get("registration:otp:" + email);

        if (expected == null || !expected.equals(request.otp()))
            throw ApiException.badRequest("Invalid or expired verification code");

        String pending = redis.opsForValue().get("registration:data:" + email);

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

            redis.delete(java.util.List.of("registration:data:" + email,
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
        // Accounts only exist after the registration OTP was confirmed, so a row in `users`
        // means the email has been verified. An unknown email is reported as such.
        Users user = userRepository.findByEmailIgnoreCase(request.email().trim())
                .orElseThrow(() -> ApiException.notFound("No account found with this email. Please register first."));

        if (user.getPasswordHash() == null)
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    "This account uses Google/GitHub sign-in. Use that, or reset your password to set one.");

        if (!encoder.matches(request.password(), user.getPasswordHash()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect password");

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

    private static final Duration RESET_TTL = Duration.ofMinutes(10);
    private static final Duration RESET_RESEND_COOLDOWN = Duration.ofSeconds(30);
    private static final int RESET_MAX_ATTEMPTS = 5;

    private static String resetOtpKey(String email) {
        return "pwd-reset:otp:" + email;
    }

    private static String resetAttemptsKey(String email) {
        return "pwd-reset:attempts:" + email;
    }

    private static String resetCooldownKey(String email) {
        return "pwd-reset:cooldown:" + email;
    }

    @Override
    public void forgotPassword(String rawEmail) {
        String email = rawEmail.trim().toLowerCase();

        // 1. The email must belong to a registered account BEFORE any code is created or sent.
        Users user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No account found with this email"));

        // 2. Basic resend throttle.
        Boolean allowed = redis.opsForValue().setIfAbsent(resetCooldownKey(email), "1", RESET_RESEND_COOLDOWN);
        if (!Boolean.TRUE.equals(allowed))
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Please wait a few seconds before requesting another code");

        String otp = String.format("%06d", new SecureRandom().nextInt(1_000_000));

        try {
            redis.opsForValue().set(resetOtpKey(email), otp, RESET_TTL);
            redis.delete(resetAttemptsKey(email));

            restClientBuilder.build().post().uri(notificationEmailUrl)
                    .body(java.util.Map.of(
                            "to", user.getEmail().trim().toLowerCase(),
                            "subject", "QuickChaat password reset code",
                            "body", "Your QuickChaat password reset code is " + otp
                                    + ". It expires in 10 minutes. If you did not request this, ignore this email."
                    ))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            redis.delete(List.of(resetOtpKey(email), resetCooldownKey(email)));
//            log.warn("Unable to send password reset email: {}", e.getMessage());
            log.warn("Unable to send password reset email: {}", e);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Unable to send password reset email");
        }
    }

    @Override
    public void verifyResetOtp(VerifyResetOtpRequest request) {
        checkResetOtp(request.email().trim().toLowerCase(), request.otp());
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String email = request.email().trim().toLowerCase();

        checkResetOtp(email, request.otp());

        Users user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> ApiException.notFound("No account found with this email"));

        user.setPasswordHash(encoder.encode(request.newPassword()));
        refreshTokenRepository.revokeAllForUser(user.getId());

        // Code is single-use.
        redis.delete(java.util.List.of(resetOtpKey(email), resetAttemptsKey(email), resetCooldownKey(email)));
    }

    /**
     * Validates the reset OTP for this email without consuming it; locks the code after too many wrong tries.
     */
    private void checkResetOtp(String email, String otp) {
        String expected = redis.opsForValue().get(resetOtpKey(email));

        if (expected == null)
            throw ApiException.badRequest("Invalid or expired verification code");

        boolean match = java.security.MessageDigest.isEqual(
                expected.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                otp.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        if (!match) {
            Long attempts = redis.opsForValue().increment(resetAttemptsKey(email));
            if (attempts != null && attempts == 1)
                redis.expire(resetAttemptsKey(email), RESET_TTL);
            if (attempts != null && attempts >= RESET_MAX_ATTEMPTS) {
                redis.delete(resetOtpKey(email));
                throw ApiException.badRequest("Too many wrong attempts. Please request a new code");
            }
            throw ApiException.badRequest("Invalid or expired verification code");
        }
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
