package com.quickchaat.payment.service;


import com.quickchaat.common.common.*;
import com.quickchaat.payment.model.Payment;

import com.quickchaat.payment.dto.Dtos.*;



import java.util.UUID;


import org.springframework.data.domain.Pageable;


public interface PaymentService {
    public InitiateResponse initiate(InitiateRequest request);

    public PaymentResponse verify(AuthUser caller, UUID paymentId, boolean success, String providerRef);

    public Payment complete(Payment payment, boolean success, String providerRef);

    public PaymentResponse webhook(WebhookRequest request);

    public PaymentResponse refund(UUID paymentId);

    public void refundForOrder(UUID orderId);

    public PaymentResponse get(UUID id);

    public PaymentResponse byOrder(UUID orderId);

    public PageResponse<PaymentResponse> history(Long customerId, Pageable pageable);
}
