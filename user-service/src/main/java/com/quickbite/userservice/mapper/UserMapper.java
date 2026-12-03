package com.quickbite.userservice.mapper;


import com.quickbite.userservice.dto.Dtos.*;
import com.quickbite.userservice.model.Users;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(Users user);
}
