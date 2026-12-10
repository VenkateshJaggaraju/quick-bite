package com.quickbite.userservice.service;

import com.quickbite.userservice.constants.Role;
import com.quickbite.userservice.dto.Dtos.*;
import com.quickbite.common.common.PageResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse createAdmin(AdminCreateRequest request);

    UserResponse get(Long id);

    UserResponse updateName(Long id, String fullName);

    UserResponse updatePhone(Long id, String phone);

    UserResponse setActive(Long id, boolean active);

    PageResponse<UserResponse> list(String q, Role role, Boolean active, Pageable pageable);
}
