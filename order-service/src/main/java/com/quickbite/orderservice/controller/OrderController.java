package com.quickbite.orderservice.controller;

import com.quickbite.common.common.AuthUser;
import com.quickbite.orderservice.dto.Dtos.*;
import com.quickbite.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse placeOrder(@AuthenticationPrincipal AuthUser user,
                               @Valid @RequestBody PlaceOrderRequest request){
        return orderService.placeOrder(user.id(), request);
    }
}
