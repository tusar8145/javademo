package com.example.demo.payment.cache;

import com.example.demo.model.PaymentSource;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

// Redis e ei record ta JSON hoye thake.
// Key: demo:emi-payment:{paymentId}   Value: {"paymentId":5,"loanId":1,"amount":1000.00,...}
public record RecentPayment(
        Long paymentId,
        Long loanId,
        Long userId,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentSource source,
        BigDecimal remainingAfter,
        Instant paidAt) {
}
