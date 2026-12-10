package com.quickbite.payment.service;

import org.springframework.beans.factory.annotation.Autowired;
import com.quickbite.common.common.*;
import com.quickbite.payment.model.Payment;
import com.quickbite.payment.model.Payment.Status;
import com.quickbite.payment.dto.Dtos.*;
import com.quickbite.payment.mapper.PaymentMapper;
import com.quickbite.payment.repo.PaymentRepository;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

public interface PaymentService {
    public InitiateResponse initiate(InitiateRequest r);
    public PaymentResponse verify(AuthUser caller, UUID paymentId, boolean success, String providerRef);
    public Payment complete(Payment p, boolean success, String providerRef);
    public PaymentResponse webhook(WebhookRequest w);
    public PaymentResponse refund(UUID paymentId);
    public void refundForOrder(UUID orderId);
    public PaymentResponse get(UUID id);
    public PaymentResponse byOrder(UUID orderId);
    public PageResponse<PaymentResponse> history(Long customerId, Pageable p);
}
