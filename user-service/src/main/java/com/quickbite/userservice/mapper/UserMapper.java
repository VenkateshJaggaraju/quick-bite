package com.quickbite.userservice.mapper;


import com.quickbite.userservice.dto.Dtos.*;
import com.quickbite.userservice.model.Users;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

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
}
