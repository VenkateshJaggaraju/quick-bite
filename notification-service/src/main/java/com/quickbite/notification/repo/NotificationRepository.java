package com.quickbite.notification.repo;

import com.quickbite.notification.model.Notification;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificationRepository extends MongoRepository<Notification, String> {
    Page<Notification> findByUserId(Long userId, Pageable pageable);

    Optional<Notification> findByIdAndUserId(String id, Long userId);

    long countByUserIdAndReadFalse(Long userId);
}
