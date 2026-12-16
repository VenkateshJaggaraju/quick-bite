package com.quickbite.notification.service.impl;

import com.quickbite.common.common.ApiException;
import com.quickbite.common.common.PageResponse;
import com.quickbite.notification.client.UserClient;
import com.quickbite.notification.client.UserClient.UserInfo;
import com.quickbite.notification.dto.Dtos.NotificationResponse;
import com.quickbite.notification.dto.Dtos.PreferencesResponse;
import com.quickbite.notification.mapper.NotificationMapper;
import com.quickbite.notification.mapper.PreferencesMapper;
import com.quickbite.notification.model.Notification;
import com.quickbite.notification.model.Preferences;
import com.quickbite.notification.repo.NotificationRepository;
import com.quickbite.notification.repo.PreferencesRepository;
import com.quickbite.notification.constants.Channels.EmailSender;
import com.quickbite.notification.constants.Channels.SmsSender;
import com.quickbite.notification.service.NotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class NotificationServiceImpl implements NotificationService {
    @Autowired
    private NotificationRepository notificationRepository;
    @Autowired
    private PreferencesRepository preferencesRepository;
    @Autowired
    private MongoTemplate mongoDB;
    @Autowired
    private UserClient userClient;
    @Autowired
    private EmailSender emailSender;
    @Autowired
    private SmsSender smsSender;
    @Autowired
    private NotificationMapper notificationMapper;
    @Autowired
    private PreferencesMapper preferencesMapper;

    /** Stores an in-app notification when push is enabled and sends enabled external channels. */
    @Override
    public void sendEmail(String to, String subject, String body) {
        emailSender.send(to, subject, body);
    }

    @Override
    public void send(Long userId, String type, String title, String body) {
        Preferences preferences = findPreferences(userId);
        if (preferences.isPush()) {
            notificationRepository.save(notificationMapper.toEntity(userId, type, title, body));
        }
        if (!preferences.isEmail() && !preferences.isSms()) {
            return;
        }

        UserInfo user = userClient.get(userId);
        if (user == null) {
            return;
        }
        try {
            if (preferences.isEmail() && user.email() != null) {
                emailSender.send(user.email(), title, body);
            }
            if (preferences.isSms() && user.phone() != null) {
                smsSender.send(user.phone(), title + ": " + body);
            }
        } catch (Exception e) {
            log.warn("Channel delivery failed for user {}: {}", userId, e.getMessage());
        }
    }

    @Override
    public PageResponse<NotificationResponse> list(Long userId, Pageable pageable) {
        return PageResponse.of(notificationRepository.findByUserId(userId, pageable)
                .map(notificationMapper::toResponse));
    }

    @Override
    public NotificationResponse get(Long userId, String id) {
        return notificationMapper.toResponse(findNotification(userId, id));
    }

    @Override
    public long unread(Long userId) {
        return notificationRepository.countByUserIdAndReadFalse(userId);
    }

    @Override
    public NotificationResponse markRead(Long userId, String id) {
        Notification notification = findNotification(userId, id);
        notification.setRead(true);
        return notificationMapper.toResponse(notificationRepository.save(notification));
    }

    @Override
    public void markAllRead(Long userId) {
        Query query = Query.query(Criteria.where("userId").is(userId).and("read").is(false));
        mongoDB.updateMulti(query, Update.update("read", true), Notification.class);
    }

    @Override
    public PreferencesResponse prefs(Long userId) {
        return preferencesMapper.toResponse(findPreferences(userId));
    }

    @Override
    public PreferencesResponse savePrefs(Long userId, boolean emailOn, boolean smsOn, boolean pushOn) {
        Preferences preferences = findPreferences(userId);
        preferencesMapper.update(emailOn, smsOn, pushOn, preferences);
        return preferencesMapper.toResponse(preferencesRepository.save(preferences));
    }

    private Notification findNotification(Long userId, String id) {
        return notificationRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> ApiException.notFound("Notification not found"));
    }

    private Preferences findPreferences(Long userId) {
        return preferencesRepository.findById(userId).orElseGet(() -> preferencesMapper.toEntity(userId));
    }
}
