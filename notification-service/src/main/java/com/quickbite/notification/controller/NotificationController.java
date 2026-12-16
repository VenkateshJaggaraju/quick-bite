package com.quickbite.notification.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.AuthUser;
import com.quickbite.common.common.PageResponse;
import com.quickbite.notification.dto.Dtos.NotificationResponse;
import com.quickbite.notification.dto.Dtos.PreferencesResponse;
import com.quickbite.notification.service.NotificationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Map;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class NotificationController {
    @Autowired
    private NotificationService notificationService;

    record PrefsRequest(boolean email, boolean sms, boolean push) {
    }

    record SendRequest(@NotNull Long userId, String type, @NotBlank String title, @NotBlank String body) {
    }
    record EmailRequest(@jakarta.validation.constraints.Email @NotBlank String to,
                        @NotBlank String subject, @NotBlank String body) {}

    @PostMapping("/internal/notifications/email")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void sendEmail(@Valid @RequestBody EmailRequest request) {
        notificationService.sendEmail(request.to(), request.subject(), request.body());
    }

    @GetMapping("/api/notifications")
    @PreAuthorize("isAuthenticated()")
    public PageResponse<NotificationResponse> list(@AuthenticationPrincipal AuthUser user,
                                                   Pageable pageable) {
        return notificationService.list(user.id(), pageable);
    }

    @GetMapping("/api/notifications/unread-count")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Long> unread(@AuthenticationPrincipal AuthUser user) {
        return Map.of("count", notificationService.unread(user.id()));
    }

    @GetMapping("/api/notifications/preferences")
    @PreAuthorize("isAuthenticated()")
    public PreferencesResponse prefs(@AuthenticationPrincipal AuthUser user) {
        return notificationService.prefs(user.id());
    }

    @PutMapping("/api/notifications/preferences")
    @PreAuthorize("isAuthenticated()")
    public PreferencesResponse savePrefs(@AuthenticationPrincipal AuthUser user, @RequestBody PrefsRequest request) {
        return notificationService.savePrefs(user.id(), request.email(), request.sms(), request.push());
    }

    @PatchMapping("/api/notifications/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("isAuthenticated()")
    public void readAll(@AuthenticationPrincipal AuthUser user) {
        notificationService.markAllRead(user.id());
    }

    @GetMapping("/api/notifications/{id}")
    @PreAuthorize("isAuthenticated()")
    public NotificationResponse get(@AuthenticationPrincipal AuthUser user, @PathVariable String id) {
        return notificationService.get(user.id(), id);
    }

    @PatchMapping("/api/notifications/{id}/read")
    @PreAuthorize("isAuthenticated()")
    public NotificationResponse read(@AuthenticationPrincipal AuthUser user, @PathVariable String id) {
        return notificationService.markRead(user.id(), id);
    }

    @PostMapping("/internal/notifications/send")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void send(@Valid @RequestBody SendRequest request) {
        notificationService.send(request.userId(), request.type() == null ? "GENERAL" : request.type(), request.title(), request.body());
    }
}
