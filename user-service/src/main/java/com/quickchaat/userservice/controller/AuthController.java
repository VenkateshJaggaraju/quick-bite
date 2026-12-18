package com.quickchaat.userservice.controller;

import com.quickchaat.userservice.dto.Dtos.*;
import com.quickchaat.userservice.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public java.util.Map<String, String> register(@Valid @RequestBody RegisterRequest request){
        authService.register(request);
        return java.util.Map.of("message", "Verification code sent",
                "verificationPath", "/verify-email?email=" + java.net.URLEncoder.encode(request.email(), java.nio.charset.StandardCharsets.UTF_8));
    }

    @PostMapping("/register/verify")
    public AuthResponse verifyRegistration(@Valid @RequestBody VerifyRegistrationRequest request) {
        return authService.verifyRegistration(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }

    @PostMapping("/refresh-token")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request){
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@Valid @RequestBody RefreshRequest request){
        authService.logout(request.refreshToken());
    }

    @PostMapping("/forgot-password")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public Map<String, String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request){
        // Unknown email -> ApiException 404, so the client never reaches the OTP page for a wrong address.
        authService.forgotPassword(request.email());
        return java.util.Map.of("message", "Password reset code sent");
    }

    @PostMapping("/verify-reset-otp")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void verifyResetOtp(@Valid @RequestBody VerifyResetOtpRequest request){
        authService.verifyResetOtp(request);
    }

    @PostMapping("/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void resetPassword(@Valid @RequestBody ResetPasswordRequest request){
        authService.resetPassword(request);
    }

}
