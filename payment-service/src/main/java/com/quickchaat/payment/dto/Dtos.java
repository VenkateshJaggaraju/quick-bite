package com.quickchaat.payment.dto;

import com.quickchaat.payment.model.Payment.Status;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class Dtos {
    private Dtos() {
    }

    public record InitiateRequest(@NotNull UUID orderId, @NotNull Long customerId,
                                  @NotNull @Positive BigDecimal amount) {
    }

    public record InitiateResponse(UUID paymentId, String status) {
    }

    /**
     * In the mock provider, the client "completes" the checkout by calling verify with the outcome.
     */
    public record VerifyRequest(boolean success, String providerRef) {
    }

    public record WebhookRequest(@NotNull UUID paymentId, boolean success, String providerRef) {
    }

    public record PaymentResponse(UUID id, UUID orderId, Long customerId, BigDecimal amount, Status status,
                                  String providerRef, Instant createdAt) {
    }
}
