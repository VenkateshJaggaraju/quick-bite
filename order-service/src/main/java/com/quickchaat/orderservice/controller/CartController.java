package com.quickchaat.orderservice.controller;


import com.quickchaat.common.common.AuthUser;
import com.quickchaat.orderservice.dto.Dtos.*;
import com.quickchaat.orderservice.service.CartService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@PreAuthorize("hasRole('CUSTOMER')")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping
    public CartResponse get(@AuthenticationPrincipal AuthUser user) {
        return cartService.get(user.id());
    }

    @PostMapping("/items")
    public CartResponse add(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody AddCartItemRequest request) {
        return cartService.add(user.id(), request);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse update(@AuthenticationPrincipal AuthUser user, @PathVariable Long itemId, @Valid @RequestBody QuantityRequest request) {
        return cartService.setQuantity(user.id(), itemId, request.quantity());
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse remove(@AuthenticationPrincipal AuthUser user, @PathVariable Long itemId) {
        return cartService.remove(user.id(), itemId);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void clear(@AuthenticationPrincipal AuthUser user) {
        cartService.clear(user.id());
    }
}
