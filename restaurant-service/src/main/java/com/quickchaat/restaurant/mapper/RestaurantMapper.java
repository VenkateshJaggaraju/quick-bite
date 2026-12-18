package com.quickchaat.restaurant.mapper;

import com.quickchaat.restaurant.model.Restaurant;
import com.quickchaat.restaurant.dto.Dtos.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.BeanMapping;

@Mapper(componentModel = "spring")
public interface RestaurantMapper {
    @Mapping(target = "distanceKm", ignore = true)
    @Mapping(target = "latitude", expression = "java(com.quickchaat.restaurant.util.CoordinateFormatter.formatLatitude(r.getLatitude()))")
    @Mapping(target = "longitude", expression = "java(com.quickchaat.restaurant.util.CoordinateFormatter.formatLongitude(r.getLongitude()))")
    RestaurantResponse toResponse(Restaurant r);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "open", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Restaurant toEntity(RestaurantRequest r);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "ownerId", ignore = true)
    @Mapping(target = "open", ignore = true)
    @Mapping(target = "approvalStatus", ignore = true)
    @Mapping(target = "rejectionReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void update(RestaurantRequest r, @MappingTarget Restaurant target);
}
