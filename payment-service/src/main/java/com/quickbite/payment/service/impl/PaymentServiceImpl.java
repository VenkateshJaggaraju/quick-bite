package com.quickbite.payment.service.impl;

import com.quickbite.payment.service.PaymentService;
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

/** Mock provider. Swap `capture/refund` for Razorpay/Stripe calls; the saga events stay identical. */
@Service @RequiredArgsConstructor @Slf4j @Transactional
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository payments;
    @Autowired
    private PaymentMapper mapper;
    private final EventPublisher events;

    public InitiateResponse initiate(InitiateRequest r) {
        Payment p = payments.findByOrderId(r.orderId()).orElseGet(() -> {
            Payment n = new Payment();
            n.setOrderId(r.orderId()); n.setCustomerId(r.customerId()); n.setAmount(r.amount());
            return payments.save(n);
        });
        events.publish(Topology.PAYMENT_INITIATED, new Events.PaymentInitiated(p.getOrderId(), p.getId(), p.getCustomerId(), p.getAmount()));
        return new InitiateResponse(p.getId(), p.getStatus().name());
    }

    public PaymentResponse verify(AuthUser caller, UUID paymentId, boolean success, String providerRef) {
        Payment p = find(paymentId);
        if (caller != null && "CUSTOMER".equals(caller.role()) && !p.getCustomerId().equals(caller.id())) throw ApiException.forbidden("Not your payment");
        return mapper.toResponse(complete(p, success, providerRef));
    }

    /** Idempotent: repeated webhook / verify calls on a finished payment are no-ops. */
    public Payment complete(Payment p, boolean success, String providerRef) {
        if (p.getStatus() != Status.INITIATED) return p;
        p.setUpdatedAt(Instant.now()); p.setProviderRef(providerRef != null ? providerRef : "mock_" + UUID.randomUUID());
        if (success) {
            p.setStatus(Status.SUCCESS);
            events.publish(Topology.PAYMENT_SUCCESS, new Events.PaymentSuccessful(p.getOrderId(), p.getId()));
        } else {
            p.setStatus(Status.FAILED); p.setFailureReason("Declined by provider");
            events.publish(Topology.PAYMENT_FAILED, new Events.PaymentFailed(p.getOrderId(), p.getFailureReason()));
        }
        return p;
    }

    public PaymentResponse webhook(WebhookRequest w) { // TODO: verify provider signature header before trusting
        return mapper.toResponse(complete(find(w.paymentId()), w.success(), w.providerRef()));
    }

    public PaymentResponse refund(UUID paymentId) {
        Payment p = find(paymentId);
        if (p.getStatus() == Status.REFUNDED) return mapper.toResponse(p);
        if (p.getStatus() != Status.SUCCESS) throw ApiException.conflict("Only successful payments can be refunded");
        p.setStatus(Status.REFUNDED); p.setUpdatedAt(Instant.now());
        log.info("Refunded {} for order {}", p.getAmount(), p.getOrderId());
        return mapper.toResponse(p);
    }

    /** Saga compensation: OrderCancelled(refundRequired=true) */
    public void refundForOrder(UUID orderId) { payments.findByOrderId(orderId).ifPresent(p -> { if (p.getStatus() == Status.SUCCESS) refund(p.getId()); }); }

    @Transactional(readOnly = true) public PaymentResponse get(UUID id) { return mapper.toResponse(find(id)); }
    @Transactional(readOnly = true) public PaymentResponse byOrder(UUID orderId) { return mapper.toResponse(payments.findByOrderId(orderId).orElseThrow(() -> ApiException.notFound("No payment for order"))); }
    @Transactional(readOnly = true)
    public PageResponse<PaymentResponse> history(Long customerId, Pageable p) { return PageResponse.of(payments.findByCustomerId(customerId, p).map(mapper::toResponse)); }
    private Payment find(UUID id) { return payments.findById(id).orElseThrow(() -> ApiException.notFound("Payment not found")); }
}
