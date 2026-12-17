package com.quickchaat.orderservice.service;

import com.quickchaat.orderservice.dto.Dtos.*;

public interface CartService{
    CartResponse get(Long customerId);

    CartResponse add(Long customerId, AddCartItemRequest request);

    CartResponse setQuantity(Long customerId, Long menuItemId, int quantity);

    CartResponse remove(Long customerId, Long menuItemId);

    void clear(Long customerId);
}
