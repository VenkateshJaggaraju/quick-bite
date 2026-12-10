package com.quickbite.userservice.service.impl;

import com.quickbite.common.common.ApiException;
import com.quickbite.common.common.PageResponse;
import com.quickbite.userservice.constants.Role;
import com.quickbite.userservice.dto.Dtos.AdminCreateRequest;
import com.quickbite.userservice.dto.Dtos.UserResponse;
import com.quickbite.userservice.mapper.UserMapper;
import com.quickbite.userservice.model.Users;
import com.quickbite.userservice.repo.UserRepository;
import com.quickbite.userservice.specification.UserSpecs;
import com.quickbite.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserServiceImpl implements UserService {
    @Autowired
    private UserRepository users;
    @Autowired
    private UserMapper mapper;
    @Autowired
    private PasswordEncoder encoder;

    /** Creates an additional administrator. Controller restricts this operation to ADMIN. */
    public UserResponse createAdmin(AdminCreateRequest request) {
        if (users.existsByEmailIgnoreCase(request.email()))
            throw ApiException.conflict("Email already registered");
        Users admin = new Users();
        admin.setEmail(request.email().toLowerCase());
        admin.setPasswordHash(encoder.encode(request.password()));
        admin.setFullName(request.fullName());
        admin.setPhone(request.phone());
        admin.setRole(Role.ADMIN); // Never accept role from request body
        admin.setActive(true);
        return mapper.toResponse(users.save(admin));
    }

    private Users find(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    public UserResponse updateName(Long id, String fullName) {
        Users u = find(id);
        u.setFullName(fullName);
        return mapper.toResponse(u);
    }

    public UserResponse updatePhone(Long id, String phone) {
        Users u = find(id);
        u.setPhone(phone);
        return mapper.toResponse(u);
    }

    public UserResponse setActive(Long id, boolean active) {
        Users u = find(id);
        u.setActive(active);
        return mapper.toResponse(u);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(String q, Role role, Boolean active, Pageable pageable) {
        return PageResponse.of(users.findAll(UserSpecs.search(q, role, active), pageable).map(mapper::toResponse));
    }
}

