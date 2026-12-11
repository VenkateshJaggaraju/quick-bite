package com.quickbite.userservice.controller;

import com.quickbite.common.common.PageResponse;
import com.quickbite.userservice.constants.Role;
import com.quickbite.userservice.dto.Dtos.AdminCreateRequest;
import com.quickbite.userservice.dto.Dtos.StatusRequest;
import com.quickbite.userservice.dto.Dtos.UserResponse;
import com.quickbite.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    @Autowired
    private UserService userService;

    @GetMapping
    public PageResponse<UserResponse> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) Boolean active,
            Pageable pageable) {
        return userService.list(q, role, active, pageable);
    }

    @PatchMapping("/{id}/status")
    public UserResponse status(@PathVariable Long id, @Valid @RequestBody StatusRequest request) {
        return userService.setActive(id, request.active());
    }

    @PostMapping("/admins")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createAdmin(@Valid @RequestBody AdminCreateRequest request) {
        return userService.createAdmin(request);
    }
}
