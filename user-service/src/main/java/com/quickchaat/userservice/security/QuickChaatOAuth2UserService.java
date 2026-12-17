package com.quickchaat.userservice.security;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/** Loads provider profile and obtains a verified/private GitHub email when needed. */
@Service
public class QuickChaatOAuth2UserService extends DefaultOAuth2UserService {
    private final RestTemplate rest = new RestTemplate();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User user = super.loadUser(request);
        if (!"github".equals(request.getClientRegistration().getRegistrationId())) return user;
        Map<String, Object> attrs = new java.util.HashMap<>(user.getAttributes());
        if (attrs.get("email") == null || String.valueOf(attrs.get("email")).isBlank()) {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(request.getAccessToken().getTokenValue());
            headers.set("Accept", "application/vnd.github+json");
            var response = rest.exchange("https://api.github.com/user/emails", HttpMethod.GET,
                    new HttpEntity<>(headers), List.class);
            Object body = response.getBody();
            if (body instanceof List<?> emails) {
                for (Object item : emails) {
                    if (item instanceof Map<?, ?> email && Boolean.TRUE.equals(email.get("primary"))
                            && Boolean.TRUE.equals(email.get("verified"))) {
                        attrs.put("email", email.get("email"));
                        attrs.put("email_verified", true);
                        break;
                    }
                }
            }
        }
        return new org.springframework.security.oauth2.core.user.DefaultOAuth2User(
                user.getAuthorities(), attrs, "id");
    }
}
