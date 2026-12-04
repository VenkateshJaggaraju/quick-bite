package com.quickbite.userservice.security;

import com.quickbite.userservice.model.Users;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public record QuickBiteUserDetails(Long id, String email, String password, String role, boolean active)
    implements UserDetails {
    public static QuickBiteUserDetails from(Users user) {
        return new QuickBiteUserDetails(user.getId(), user.getEmail(), user.getPasswordHash(),
                user.getRole().name(), user.isActive());
    }

    @Override
    public List<org.springframework.security.core.GrantedAuthority> getAuthorities() {
        return List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_" + role));
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
