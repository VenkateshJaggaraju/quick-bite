package com.quickchaat.orderservice.mapper;

import com.quickchaat.orderservice.dto.Dtos.OrderResponse;
import com.quickchaat.orderservice.model.Order;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = OrderItemMapper.class)
public interface OrderMapper {
    OrderResponse toResponse(Order order);
}
