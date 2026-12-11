package com.quickbite.inventory.mapper;

import com.quickbite.inventory.model.InventoryItem;
import com.quickbite.inventory.dto.Dtos.InventoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    @Mapping(target = "available", expression = "java(item.available())")
    InventoryResponse toResponse(InventoryItem item);
}
