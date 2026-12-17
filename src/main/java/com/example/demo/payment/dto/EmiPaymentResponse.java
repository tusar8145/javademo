package com.example.demo.payment.dto;

import com.example.demo.model.EmiPayment;
import com.example.demo.model.PaymentSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record EmiPaymentResponse(
        Long id,
        Long loanId,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentSource source,
        LocalDateTime createdAt) {

    public static EmiPaymentResponse from(EmiPayment payment) {
        return new EmiPaymentResponse(
                payment.getId(),
                payment.getLoan().getId(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getSource(),
                payment.getCreatedAt());
    }
}
