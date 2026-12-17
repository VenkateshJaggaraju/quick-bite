package com.quickchaat.userservice.security;

import com.quickchaat.userservice.service.OAuthLoginService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
public class OAuthLoginSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    private OAuthLoginService oAuthLoginService;
    @Autowired
    private ObjectMapper objectMapper;

    @Value("${quickchaat.oauth2.frontend-success-url}")
    private String frontendSuccessUrl;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {
        if (!(authentication instanceof OAuth2AuthenticationToken oauth)){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        var auth = oAuthLoginService.login(oauth);

        String json = objectMapper.writeValueAsString(auth);
        String encoded = Base64.getUrlEncoder()
                                .withoutPadding()
                                .encodeToString(
                                        json.getBytes(StandardCharsets.UTF_8)
                                );

        // Token payload is placed in URL fragment (not sent in HTTP request/referrer);
        // frontend must consume and clear it.
        response.sendRedirect(frontendSuccessUrl + "#qb_auth=" +
                URLEncoder.encode(encoded, StandardCharsets.UTF_8));
    }
}
