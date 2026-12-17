package com.quickchaat.payment.mapper;

import com.quickchaat.payment.model.Payment;
import com.quickchaat.payment.dto.Dtos.InitiateRequest;
import com.quickchaat.payment.dto.Dtos.InitiateResponse;
import com.quickchaat.payment.dto.Dtos.PaymentResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {
    PaymentResponse toResponse(Payment payment);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "providerRef", ignore = true)
    @Mapping(target = "failureReason", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Payment toPayment(InitiateRequest request);

    InitiateResponse toInitiateResponse(Payment payment);
}
