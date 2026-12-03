package com.quickbite.userservice.service;

import com.quickbite.userservice.dto.Dtos.*;
import jakarta.validation.Valid;

public interface AuthService {
    AuthResponse register(@Valid RegisterRequest request);

    AuthResponse login(@Valid LoginRequest request);
}
