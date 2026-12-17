package com.quickchaat.orderservice.mapper;

import com.quickchaat.orderservice.dto.Dtos.OrderItemResponse;
import com.quickchaat.orderservice.model.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    OrderItemResponse toResponse(OrderItem item);
}
