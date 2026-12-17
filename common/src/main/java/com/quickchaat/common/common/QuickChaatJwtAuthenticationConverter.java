package com.quickchaat.common.common;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class QuickChaatJwtAuthenticationConverter
        implements Converter<Jwt, AbstractOAuth2TokenAuthenticationToken<Jwt>> {
    @Override
    public AbstractOAuth2TokenAuthenticationToken<Jwt> convert(Jwt jwt) {
        String role = jwt.getClaimAsString("role");
        if (role == null || role.isBlank())
            throw new JwtException("JWT missing role claim");
        AuthUser user = new AuthUser(Long.valueOf(jwt.getSubject()), role);
        return new QuickChaatJwtAuthenticationToken(user, jwt,
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }
}
