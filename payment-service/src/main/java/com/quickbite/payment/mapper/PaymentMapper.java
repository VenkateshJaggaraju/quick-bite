package com.quickbite.payment.mapper;

import com.quickbite.payment.model.Payment;
import com.quickbite.payment.dto.Dtos.PaymentResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PaymentMapper { PaymentResponse toResponse(Payment p); }
