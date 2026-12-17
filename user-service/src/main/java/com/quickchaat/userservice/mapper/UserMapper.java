package com.quickchaat.userservice.mapper;


import com.quickchaat.userservice.dto.Dtos.*;
import com.quickchaat.userservice.model.Users;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Entity <- DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Users toEntity(RegisterRequest request);

    // DTO <- Entity
    UserResponse toResponse(Users user);

    @Mapping(target = "accessToken", source = "accessToken")
    @Mapping(target = "refreshToken", source = "refreshToken")
    @Mapping(target = "user", source = "user")
    AuthResponse toAuthResponse(String accessToken, String refreshToken, Users user);

    // OAuth profile -> User entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "passwordHash", ignore = true)
    @Mapping(target = "phone", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "email", source = "email")
    @Mapping(target = "fullName",
            expression = "java(resolveName(profile, email))")
    @Mapping(target = "role", constant = "CUSTOMER")
    @Mapping(target = "active", constant = "true")
    Users fromOAuthProfile(OAuth2User profile, String email);

    default String resolveName(OAuth2User profile, String email) {

        String name = profile.getAttribute("name");

        if (name == null || name.isBlank())
            name = profile.getAttribute("login");

        if (name == null || name.isBlank())
            name = email.substring(0, email.indexOf('@'));

        return name;
    }
}
