package com.quickbite.orderservice.service;

import com.quickbite.orderservice.dto.Dtos.*;
import jakarta.validation.Valid;

public interface OrderService {

    OrderResponse place(Long customerId, @Valid PlaceOrderRequest request);
}
