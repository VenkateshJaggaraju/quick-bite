package com.quickchaat.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class Dtos {
    private Dtos() {
    }

    public record PrefsRequest(boolean email, boolean sms, boolean push) {
    }

    public record SendRequest(@NotNull Long userId, String type, @NotBlank String title, @NotBlank String body) {
    }

    public record EmailRequest(@jakarta.validation.constraints.Email @NotBlank String to,
                        @NotBlank String subject, @NotBlank String body) {
    }

    public record NotificationResponse(String id, Long userId, String type, String title,
                                       String body, boolean read, Instant createdAt) {
    }

    public record PreferencesResponse(Long userId, boolean email, boolean sms, boolean push) {
    }
}
