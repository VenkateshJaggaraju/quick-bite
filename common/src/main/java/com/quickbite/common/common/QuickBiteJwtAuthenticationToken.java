package com.quickbite.common.common;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class QuickBiteJwtAuthenticationToken
        extends AbstractOAuth2TokenAuthenticationToken<Jwt> {
    public QuickBiteJwtAuthenticationToken(AuthUser principal,
                                           Jwt jwt,
                                           Collection<? extends GrantedAuthority> authorities) {
        super(jwt, principal, jwt.getTokenValue(), authorities);
        setAuthenticated(true);
    }

    @Override
    public Map<String, Object> getTokenAttributes() {
        return Map.of();
    }

    @Override
    public Object getCredentials(){
        return getToken().getTokenValue();
    }

    @Override
    public AuthUser getPrincipal(){
        return (AuthUser) super.getPrincipal();
    }

    @Override
    public String getName(){
        return getPrincipal().id().toString();
    }

}
