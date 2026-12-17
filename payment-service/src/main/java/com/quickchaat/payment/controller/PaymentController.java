package com.quickchaat.payment.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickchaat.common.common.AuthUser;
import com.quickchaat.common.common.PageResponse;
import com.quickchaat.payment.dto.Dtos.*;
import com.quickchaat.payment.service.PaymentService;
import jakarta.validation.Valid;

import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class PaymentController {
    @Autowired
    private PaymentService paymentService;

    /**
     * Spec: POST /api/payments - the order's own customer re-initiates / fetches the pending payment.
     */
    @PostMapping("/api/payments")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('CUSTOMER')")
    public InitiateResponse initiate(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody InitiateRequest request) {
        if (!request.customerId().equals(user.id())) throw com.quickchaat.common.common.ApiException.forbidden("Not your order");
        return paymentService.initiate(request);
    }

    @PostMapping("/internal/payments/initiate")
    public InitiateResponse initiateInternal(@Valid @RequestBody InitiateRequest request) {
        return paymentService.initiate(request);
    }

    @GetMapping("/api/payments/{paymentId}")
    @PreAuthorize("isAuthenticated()")
    public PaymentResponse get(@PathVariable UUID paymentId) {
        return paymentService.get(paymentId);
    }

    @GetMapping("/api/payments/order/{orderId}")
    @PreAuthorize("isAuthenticated()")
    public PaymentResponse byOrder(@PathVariable UUID orderId) {
        return paymentService.byOrder(orderId);
    }

    @PostMapping("/api/payments/{paymentId}/verify")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public PaymentResponse verify(@AuthenticationPrincipal AuthUser user, @PathVariable UUID paymentId, @RequestBody VerifyRequest request) {
        return paymentService.verify(user, paymentId, request.success(), request.providerRef());
    }

    @PostMapping("/api/payments/{paymentId}/refund")
    @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse refund(@PathVariable UUID paymentId) {
        return paymentService.refund(paymentId);
    }

    @GetMapping("/api/payments/history")
    @PreAuthorize("hasRole('CUSTOMER')")
    public PageResponse<PaymentResponse> history(@AuthenticationPrincipal AuthUser user,
                                                 Pageable pageable) {
        return paymentService.history(user.id(), pageable);
    }

    @PostMapping("/api/payments/webhooks/provider")
    public PaymentResponse webhook(@Valid @RequestBody WebhookRequest request) {
        return paymentService.webhook(request);
    }
}
