package com.quickchaat.userservice.service;

import com.quickchaat.userservice.dto.Dtos.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public interface AuthService {
    void register(@Valid RegisterRequest request);

    AuthResponse verifyRegistration(@Valid VerifyRegistrationRequest request);

    AuthResponse login(@Valid LoginRequest request);

    AuthResponse refresh(@NotBlank String token);

    void logout(@NotBlank String token);

    void forgotPassword(@Email @NotBlank String email);

    void verifyResetOtp(@Valid VerifyResetOtpRequest request);

    void resetPassword(@Valid ResetPasswordRequest request);
}
