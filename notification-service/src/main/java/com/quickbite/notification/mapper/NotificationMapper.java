package com.quickbite.notification.mapper;

import com.quickbite.notification.dto.Dtos.NotificationResponse;
import com.quickbite.notification.model.Notification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "read", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "userId", source = "userId")
    @Mapping(target = "type", source = "type")
    @Mapping(target = "title", source = "title")
    @Mapping(target = "body", source = "body")
    Notification toEntity(Long userId, String type, String title, String body);

    NotificationResponse toResponse(Notification notification);
}
