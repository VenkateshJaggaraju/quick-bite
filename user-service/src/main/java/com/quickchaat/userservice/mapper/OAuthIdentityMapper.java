package com.quickchaat.userservice.mapper;

import com.quickchaat.userservice.model.OAuthIdentity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OAuthIdentityMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "provider", source = "provider")
    @Mapping(target = "providerSubject", source = "subject")
    @Mapping(target = "userId", source = "userId")
    OAuthIdentity toEntity(String provider, String subject, Long userId);
}

