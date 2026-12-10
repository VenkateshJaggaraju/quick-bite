package com.quickbite.payment.controller;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.AuthUser;
import com.quickbite.common.common.PageResponse;
import com.quickbite.payment.dto.Dtos.*;
import com.quickbite.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor
public class PaymentController {
    @Autowired
    private PaymentService svc;

    /** Spec: POST /api/payments - the order's own customer re-initiates / fetches the pending payment. */
    @PostMapping("/api/payments") @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('CUSTOMER')")
    public InitiateResponse initiate(@AuthenticationPrincipal AuthUser u, @Valid @RequestBody InitiateRequest r) {
        if (!r.customerId().equals(u.id())) throw com.quickbite.common.common.ApiException.forbidden("Not your order");
        return svc.initiate(r);
    }
    @PostMapping("/internal/payments/initiate") public InitiateResponse initiateInternal(@Valid @RequestBody InitiateRequest r) { return svc.initiate(r); }

    @GetMapping("/api/payments/{paymentId}") @PreAuthorize("isAuthenticated()") public PaymentResponse get(@PathVariable UUID paymentId) { return svc.get(paymentId); }
    @GetMapping("/api/payments/order/{orderId}") @PreAuthorize("isAuthenticated()") public PaymentResponse byOrder(@PathVariable UUID orderId) { return svc.byOrder(orderId); }

    @PostMapping("/api/payments/{paymentId}/verify") @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public PaymentResponse verify(@AuthenticationPrincipal AuthUser u, @PathVariable UUID paymentId, @RequestBody VerifyRequest r) { return svc.verify(u, paymentId, r.success(), r.providerRef()); }

    @PostMapping("/api/payments/{paymentId}/refund") @PreAuthorize("hasRole('ADMIN')")
    public PaymentResponse refund(@PathVariable UUID paymentId) { return svc.refund(paymentId); }

    @GetMapping("/api/payments/history") @PreAuthorize("hasRole('CUSTOMER')")
    public PageResponse<PaymentResponse> history(@AuthenticationPrincipal AuthUser u, @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable p) { return svc.history(u.id(), p); }

    @PostMapping("/api/payments/webhooks/provider") public PaymentResponse webhook(@Valid @RequestBody WebhookRequest w) { return svc.webhook(w); }
}
