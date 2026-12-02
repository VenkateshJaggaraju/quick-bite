package com.quickbite.orderservice.service;

import com.quickbite.orderservice.dto.Dtos.*;
import jakarta.validation.Valid;

public interface OrderService {

    OrderResponse placeOrder(Long customerId, @Valid PlaceOrderRequest request);
}
