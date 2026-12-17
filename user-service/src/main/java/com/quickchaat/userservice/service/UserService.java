package com.quickchaat.userservice.service;

import com.quickchaat.userservice.constants.Role;
import com.quickchaat.userservice.dto.Dtos.*;
import com.quickchaat.common.common.PageResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    UserResponse createAdmin(AdminCreateRequest request);

    UserResponse get(Long id);

    UserResponse updateName(Long id, String fullName);

    UserResponse updatePhone(Long id, String phone);

    UserResponse setActive(Long id, boolean active);

    PageResponse<UserResponse> list(String q, Role role, Boolean active, Pageable pageable);
}
