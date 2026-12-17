package com.quickchaat.userservice.service;

import com.quickchaat.userservice.dto.Dtos.*;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

public interface OAuthLoginService {

    AuthResponse login(OAuth2AuthenticationToken authentication);
}
