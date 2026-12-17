package com.quickchaat.common.common;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class Events {

    private Events(){
    }

    public record Item(Long menuItemId,
                       String name,
                       BigDecimal unitPrice,
                       int quantity){
    }

    public record OrderCreated(UUID orderId,
                               Long customerId,
                               Long restaurantId,
                               List<Item> items,
                               BigDecimal total){
    }

    public record InventoryReserved(UUID orderId,
                                    UUID reservationId){
    }

    public record InventoryReservationFailed(UUID orderId,
                                             String reason){
    }

    public record PaymentInitiated(UUID orderId,
                                   UUID paymentId,
                                   Long customerId,
                                   BigDecimal amount){
    }

    public record PaymentSuccessful(UUID orderId,
                                    UUID paymentId){
    }

    public record PaymentFailed(UUID orderId,
                                String reason){
    }

    public record OrderConfirmed(UUID orderId,
                                 Long customerId,
                                 Long restaurantId){
    }

    public record OrderStatusChanged(UUID orderId,
                                     Long customerId,
                                     Long restaurantId,
                                     String status,
                                     String message){
    }

    public record OrderReadyForPickup(UUID orderId,
                                      Long customerId,
                                      Long restaurantId){
    }

    public record DeliveryAssigned(UUID orderId,
                                   Long customerId,
                                   Long deliveryId,
                                   Long partnerId){
    }

    public record OrderPickedUp(UUID orderId,
                                Long customerId){
    }

    public record OrderDelivered(UUID orderId,
                                 Long customerId){
    }

    public record OrderCancelled(UUID orderId,
                                 Long customerId,
                                 String reason,
                                 boolean refundRequired){
    }
}
