package com.quickbite.userservice.service;

import com.quickbite.userservice.dto.Dtos.*;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;

public interface OAuthLoginService {

    AuthResponse login(OAuth2AuthenticationToken authentication);
}
