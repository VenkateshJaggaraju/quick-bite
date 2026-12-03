package com.quickbite.common.common;

import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class QuickBiteJwtAuthenticationConvertor
        implements Converter<Jwt, AbstractOAuth2TokenAuthenticationToken<Jwt>> {
    @Override
    public AbstractOAuth2TokenAuthenticationToken<Jwt> convert(Jwt jwt) {
//        @Nullable String role = jwt.getClaimAsString("role");
        String role = jwt.getClaimAsString("role");

        if (role == null || role.isBlank())
            throw new JwtException("JWT missing role claim");

        AuthUser user = new AuthUser(Long.valueOf(jwt.getSubject()), role);

        return new QuickBiteJwtAuthenticationToken(user,
                jwt,
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }
}
