package com.quickbite.notification.dto;

import java.time.Instant;

public final class Dtos {
    private Dtos() { }

    public record NotificationResponse(String id, Long userId, String type, String title,
                                       String body, boolean read, Instant createdAt) { }

    public record PreferencesResponse(Long userId, boolean email, boolean sms, boolean push) { }
}
