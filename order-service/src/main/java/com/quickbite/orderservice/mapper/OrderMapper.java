package com.quickbite.orderservice.mapper;

import com.quickbite.orderservice.dto.Dtos.OrderResponse;
import com.quickbite.orderservice.model.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = OrderItemMapper.class)
public interface OrderMapper {
    OrderResponse toResponse(Order order);
}
