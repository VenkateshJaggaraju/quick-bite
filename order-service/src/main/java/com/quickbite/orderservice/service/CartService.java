package com.quickbite.orderservice.service;

import com.quickbite.orderservice.dto.Dtos.*;

public interface CartService{
    CartResponse get(Long user);
}
