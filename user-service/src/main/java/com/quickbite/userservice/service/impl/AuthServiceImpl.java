package com.quickbite.userservice.service.impl;

import com.quickbite.common.common.ApiException;
import com.quickbite.userservice.constants.Role;
import com.quickbite.userservice.dto.Dtos.*;
import com.quickbite.userservice.mapper.UserMapper;
import com.quickbite.userservice.model.RefreshToken;
import com.quickbite.userservice.model.Users;
import com.quickbite.userservice.repo.RefreshTokenRepository;
import com.quickbite.userservice.repo.UserRepository;
import com.quickbite.userservice.security.JwtService;
import com.quickbite.userservice.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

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

    @Value("7")
    private long refreshDays;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if(request.role() == Role.ADMIN)
            throw ApiException.forbidden("Cannot self-register as admin");

        if (userRepository.existsByEmailIgnoreCase(request.email()))
            throw ApiException.conflict("Email already registered");

        Users user = userMapper.toEntity(request);
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(encoder.encode(request.password()));

        return issue(userRepository.save(user));
    }

    @Override
    @Transactional
    public AuthResponse login(LoginRequest request) {
        Users user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if(!encoder.matches(request.password(), user.getPasswordHash()))
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials");

        if(!user.isActive())
            throw ApiException.forbidden("Account deactivated");

        return issue(user);
    }

    private AuthResponse issue(Users user) {

        RefreshToken token = new RefreshToken();
        token.setToken(UUID.randomUUID().toString());
        token.setUserId(user.getId());
        token.setExpiresAt(Instant.now()
                .plus(Duration.ofDays(refreshDays))
        );

        refreshTokenRepository.save(token);

        return new AuthResponse(jwtService.generate(user.getId(),
                                                    user.getEmail(),
                                                    user.getRole().name()
                                        ),
                                token.getToken(),
                                userMapper.toResponse(user)
        );
    }
}
