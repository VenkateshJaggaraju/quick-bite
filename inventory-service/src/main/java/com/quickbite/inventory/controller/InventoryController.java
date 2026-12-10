package com.quickbite.inventory.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.PageResponse;
import com.quickbite.inventory.dto.Dtos.*;
import com.quickbite.inventory.service.InventoryService;
import jakarta.validation.Valid;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
public class InventoryController {
    @Autowired
    private InventoryService inventoryService;
    private static final String STAFF = "hasAnyRole('RESTAURANT_OWNER','ADMIN')";

    @PostMapping("/api/inventory")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize(STAFF)
    public InventoryResponse create(@Valid @RequestBody CreateInventoryRequest request) {
        return inventoryService.create(request);
    }

    @GetMapping("/api/inventory/{menuItemId}")
    @PreAuthorize(STAFF)
    public InventoryResponse get(@PathVariable Long menuItemId) {
        return inventoryService.get(menuItemId);
    }

    @GetMapping("/api/inventory/restaurant/{restaurantId}")
    @PreAuthorize(STAFF)
    public PageResponse<InventoryResponse> byRestaurant(@PathVariable Long restaurantId, @PageableDefault(size = 50, sort = "menuItemId") Pageable page) {
        return inventoryService.byRestaurant(restaurantId, page);
    }

    @PutMapping("/api/inventory/{menuItemId}")
    @PreAuthorize(STAFF)
    public InventoryResponse update(@PathVariable Long menuItemId, @Valid @RequestBody UpdateInventoryRequest request) {
        return inventoryService.update(menuItemId, request);
    }

    @PatchMapping("/api/inventory/{menuItemId}/stock")
    @PreAuthorize(STAFF)
    public InventoryResponse adjust(@PathVariable Long menuItemId, @RequestBody AdjustRequest request) {
        return inventoryService.adjust(menuItemId, request.delta());
    }

    @GetMapping("/api/inventory/low-stock")
    @PreAuthorize(STAFF)
    public List<InventoryResponse> lowStock() {
        return inventoryService.lowStock();
    }

    // ---- internal (not routed by the gateway) ----
    @PostMapping("/internal/inventory/reservations")
    public ReserveResponse reserve(@Valid @RequestBody ReserveRequest request) {
        return new ReserveResponse(inventoryService.reserve(request.orderId(), request.lines()), "RESERVED");
    }

    @PostMapping("/internal/inventory/reservations/{id}/confirm")
    public void confirm(@PathVariable UUID id) {
        inventoryService.confirm(id);
    }

    @PostMapping("/internal/inventory/reservations/{id}/release")
    public void release(@PathVariable UUID id) {
        inventoryService.release(id);
    }
}
