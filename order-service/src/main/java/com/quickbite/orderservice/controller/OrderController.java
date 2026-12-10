package com.quickbite.orderservice.controller;

import com.quickbite.common.common.AuthUser;
import com.quickbite.common.common.PageResponse;
import com.quickbite.orderservice.constant.OrderStatus;
import com.quickbite.orderservice.dto.Dtos.*;
import com.quickbite.orderservice.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired
    private OrderService orders;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public OrderResponse place(@AuthenticationPrincipal AuthUser user,
                               @Valid @RequestBody PlaceOrderRequest request) {
        return orders.place(user.id(), request);
    }

    @GetMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public PageResponse<OrderResponse> mine(@AuthenticationPrincipal AuthUser user, @RequestParam(required = false) OrderStatus status,
                                            @PageableDefault(size = 10, sort = "createdAt", direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return orders.mine(user.id(), status, pageable);
    }

    @GetMapping("/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public OrderResponse get(@AuthenticationPrincipal AuthUser user, @PathVariable UUID orderId) {
        return orders.get(user, orderId);
    }

    @GetMapping("/{orderId}/status")
    @PreAuthorize("isAuthenticated()")
    public StatusResponse status(@AuthenticationPrincipal AuthUser user, @PathVariable UUID orderId) {
        return orders.status(user, orderId);
    }

    @GetMapping("/{orderId}/tracking")
    @PreAuthorize("isAuthenticated()")
    public TrackingResponse tracking(@AuthenticationPrincipal AuthUser user, @PathVariable UUID orderId) {
        return orders.tracking(user, orderId);
    }

    @PostMapping("/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public OrderResponse cancel(@AuthenticationPrincipal AuthUser user, @PathVariable UUID orderId, @RequestBody(required = false) CancelRequest request) {
        return orders.cancel(user, orderId, request == null ? null : request.reason());
    }

    @GetMapping("/restaurant/{restaurantId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public PageResponse<OrderResponse> forRestaurant(@AuthenticationPrincipal AuthUser user, @PathVariable Long restaurantId,
                                                     @RequestParam(required = false) OrderStatus status,
                                                     @PageableDefault(size = 20, sort = "createdAt",
                                                             direction = org.springframework.data.domain.Sort.Direction.DESC) Pageable pageable) {
        return orders.forRestaurant(user, restaurantId, status, pageable);
    }

    /**
     * Feign target for Delivery Service (not routed by the gateway).
     */
    @GetMapping("/internal/orders/{orderId}/delivery-details")
    public DeliveryDetails deliveryDetails(@PathVariable UUID orderId) {
        return orders.deliveryDetails(orderId);
    }

    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER','ADMIN')")
    public OrderResponse updateStatus(@AuthenticationPrincipal AuthUser user, @PathVariable UUID orderId,
                                      @Valid @RequestBody StatusUpdateRequest request) {
        return orders.updateStatus(user, orderId, request);
    }
}