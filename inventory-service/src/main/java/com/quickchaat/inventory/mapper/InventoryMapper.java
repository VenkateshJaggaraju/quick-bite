package com.quickchaat.inventory.mapper;

import com.quickchaat.inventory.model.InventoryItem;
import com.quickchaat.inventory.dto.Dtos.InventoryResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryMapper {
    @Mapping(target = "available", expression = "java(item.available())")
    InventoryResponse toResponse(InventoryItem item);
}
