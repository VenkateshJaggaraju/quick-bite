package com.quickchaat.notification.mapper;

import com.quickchaat.notification.dto.Dtos.PreferencesResponse;
import com.quickchaat.notification.model.Preferences;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface PreferencesMapper {
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "sms", ignore = true)
    @Mapping(target = "push", ignore = true)
    @Mapping(target = "userId", source = "userId")
    Preferences toEntity(Long userId);

    @Mapping(target = "userId", ignore = true)
    @Mapping(target = "email", source = "emailOn")
    @Mapping(target = "sms", source = "smsOn")
    @Mapping(target = "push", source = "pushOn")
    void update(boolean emailOn, boolean smsOn, boolean pushOn, @MappingTarget Preferences preferences);

    PreferencesResponse toResponse(Preferences preferences);
}
