package com.quickchaat.orderservice.dto;

import com.quickchaat.orderservice.constant.OrderStatus;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;
import java.math.BigDecimal;
import java.util.UUID;

public final class Dtos {

    private Dtos(){
    }

    public record CartItem(Long restaurantId,
                           Long menuItemId,
                           String name,
                           BigDecimal unitPrice,
                           int quantity){
    }

    public record AddCartItemRequest(@NotNull Long restaurantId,
                                     @NotNull Long menuItemId,
                                     @NotBlank String name,
                                     @NotNull @Positive BigDecimal unitPrice,
                                     @Min(1) @Max(50) int quantity){
    }

    public record QuantityRequest(@Min(1) @Max(50) int quantity){
    }

    public record CartResponse(Long restaurantId,
                               List<CartItem> items,
                               BigDecimal subtotal){
    }

    public record PlaceOrderRequest(@NotBlank String deliveryAddress){
    }

    public record StatusUpdateRequest(@NotNull OrderStatus status,
                                      String note){
    }

    public record CancelRequest(String reason){
    }

    public record OrderSearchRequest(OrderStatus status){
    }

    public record OrderItemResponse(Long menuItemId,
                                    String name,
                                    BigDecimal unitPrice,
                                    int quantity){
    }

    public record OrderResponse(UUID id,
                                Long customerId,
                                Long restaurantId,
                                OrderStatus status,
                                BigDecimal total,
                                String deliveryAddress,
                                String cancelReason,
                                Instant createdAt,
                                List<OrderItemResponse> items){
    }

    public record StatusResponse(UUID orderId,
                                 OrderStatus status){
    }

    public record TrackingEvent(OrderStatus status,
                                String note,
                                Instant at){
    }

    public record TrackingResponse(UUID orderId,
                                   OrderStatus current,
                                   List<TrackingEvent> timeline){
    }

    public record DeliveryDetails(UUID orderId,
                                  Long customerId,
                                  Long restaurantId,
                                  String deliveryAddress){
    }

    // Feign payloads
    public record InitiatePaymentRequest(UUID orderId,
                                         Long customerId,
                                         BigDecimal amount){
    }

    public record PaymentResponse(UUID paymentId,
                                  String status){
    }
}
