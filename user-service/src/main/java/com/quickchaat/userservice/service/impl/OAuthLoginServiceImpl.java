package com.quickchaat.userservice.service.impl;

import com.quickchaat.common.common.ApiException;
import com.quickchaat.userservice.dto.Dtos.*;
import com.quickchaat.userservice.mapper.OAuthIdentityMapper;
import com.quickchaat.userservice.mapper.UserMapper;
import com.quickchaat.userservice.model.OAuthIdentity;
import com.quickchaat.userservice.model.RefreshToken;
import com.quickchaat.userservice.model.Users;
import com.quickchaat.userservice.repo.OAuthIdentityRepository;
import com.quickchaat.userservice.repo.RefreshTokenRepository;
import com.quickchaat.userservice.repo.UserRepository;
import com.quickchaat.userservice.security.JwtService;
import com.quickchaat.userservice.service.OAuthLoginService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class OAuthLoginServiceImpl implements OAuthLoginService {

    @Autowired
    private OAuthIdentityRepository oAuthIdentityRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OAuthIdentityMapper oAuthIdentityMapper;

    @Value("${quickchaat.jwt.refresh-days}")
    private long refreshDays;

    @Override
    @Transactional
    public AuthResponse login(OAuth2AuthenticationToken authentication) {

        String provider = authentication.getAuthorizedClientRegistrationId()
                                        .toLowerCase(Locale.ROOT);

        OAuth2User profile = authentication.getPrincipal();

        String subject = String.valueOf(
                                profile.getAttribute("sub") != null
                                        ? profile.getAttribute("sub")
                                        : profile.getAttribute("id")
                        );

        if (subject.isBlank() || "null".equals(subject)){
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "OAuth provider did not return a stable account ID"
            );
        }

        Users user = oAuthIdentityRepository
                .findByProviderAndProviderSubject(provider, subject)
                .flatMap(identity ->
                        userRepository.findById(identity.getUserId())
                )
                .orElseGet(() ->
                        createOrLink(provider, subject, profile)
                );

        if (!user.isActive())
            throw  ApiException.forbidden("Account deactivated");

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(UUID.randomUUID().toString());
        refreshToken.setUserId(user.getId());
        refreshToken.setExpiresAt(Instant.now().plus(Duration.ofDays(refreshDays)));
        refreshTokenRepository.save(refreshToken);

        String accessToken = jwtService.generate(user.getId(), user.getEmail(), user.getRole().name());

        return userMapper.toAuthResponse(accessToken, refreshToken.getToken(), user);
    }

    private Users createOrLink(String provider, String subject, OAuth2User profile) {

        String email = profile.getAttribute("email");

        if (email == null
                || email.isBlank()
                || Boolean.TRUE.equals(profile.getAttribute("email_verified"))
        ){
            throw new ApiException(HttpStatus.UNAUTHORIZED,
                    "OAuth provider must supply a verified email. "+
                    "Configure verified email access and try again."
            );
        }

        email = email.toLowerCase(Locale.ROOT);

        Users user = userRepository.findByEmailIgnoreCase(email).orElse(null);

        if (user == null){
            user = userRepository.save(
                        userMapper.fromOAuthProfile(profile, email)// Map OAuth profile to Users entity
                    );
        }

//      Map OAuth2AuthenticationToken provider identity to OAuthIdentity entity
        OAuthIdentity identity = oAuthIdentityMapper.toEntity(provider, subject, user.getId());
        oAuthIdentityRepository.save(identity);

        return user;
    }
}
