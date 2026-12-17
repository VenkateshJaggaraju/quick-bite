package com.quickchaat.inventory.service;


import com.quickchaat.common.common.*;
import com.quickchaat.common.common.Events.*;

import com.quickchaat.inventory.dto.Dtos.*;


import java.util.*;


import org.springframework.data.domain.Pageable;


public interface InventoryService {
    public InventoryResponse create(CreateInventoryRequest request);

    public InventoryResponse get(Long id);

    public InventoryResponse update(Long id, UpdateInventoryRequest request);

    public InventoryResponse adjust(Long id, int delta);

    public PageResponse<InventoryResponse> byRestaurant(Long restaurantId, Pageable pageable);

    public List<InventoryResponse> lowStock();

    public UUID reserve(UUID orderId, List<ReserveLine> lines);

    public void confirmForOrder(UUID orderId);

    public void confirm(UUID reservationId);

    public void releaseForOrder(UUID orderId);

    public void release(UUID reservationId);

    public void handleOrderCreated(OrderCreated event);
}
