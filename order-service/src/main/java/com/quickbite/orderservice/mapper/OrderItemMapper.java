package com.quickbite.orderservice.mapper;

import com.quickbite.orderservice.dto.Dtos.OrderItemResponse;
import com.quickbite.orderservice.model.OrderItem;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    OrderItemResponse toResponse(OrderItem item);
}
