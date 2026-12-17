package com.quickchaat.notification.service;

import com.quickchaat.common.common.PageResponse;
import com.quickchaat.notification.dto.Dtos.NotificationResponse;
import com.quickchaat.notification.dto.Dtos.PreferencesResponse;

import org.springframework.data.domain.Pageable;

public interface NotificationService {
    public void send(Long userId, String type, String title, String body);

    void sendEmail(String to, String subject, String body);

    public PageResponse<NotificationResponse> list(Long userId, Pageable pageable);

    public NotificationResponse get(Long userId, String id);

    public long unread(Long userId);

    public NotificationResponse markRead(Long userId, String id);

    public void markAllRead(Long userId);

    public PreferencesResponse prefs(Long userId);

    public PreferencesResponse savePrefs(Long userId, boolean emailOn, boolean smsOn, boolean pushOn);
}
