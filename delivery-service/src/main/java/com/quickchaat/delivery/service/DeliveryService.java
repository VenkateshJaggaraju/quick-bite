package com.quickchaat.delivery.service;

import com.quickchaat.common.common.AuthUser;
import com.quickchaat.common.common.Events.*;
import com.quickchaat.delivery.dto.Dtos.*;
import java.util.List;
import java.util.UUID;

public interface DeliveryService {

    PartnerResponse register(AuthUser user, PartnerRequest request);

    PartnerResponse me(AuthUser user);

    PartnerResponse updateMe(AuthUser user, PartnerRequest request);

    PartnerResponse setAvailable(AuthUser user, boolean available);

    PartnerResponse setLocation(AuthUser user, LocationRequest request);

    List<DeliveryResponse> myDeliveries(AuthUser user);

    void onReadyForPickup(OrderReadyForPickup event);

    void onOrderCancelled(OrderCancelled event);

    void assignInternal(UUID orderId);

    void assignPending();

    DeliveryResponse accept(AuthUser user, Long id);
    DeliveryResponse pickup(AuthUser user, Long id);
    DeliveryResponse complete(AuthUser user, Long id);
    DeliveryResponse cancel(AuthUser user, Long id);
    DeliveryResponse get(AuthUser user, Long id);
    DeliveryResponse byOrder(AuthUser user, UUID orderId);
    TrackingResponse tracking(AuthUser user, Long id);
}
