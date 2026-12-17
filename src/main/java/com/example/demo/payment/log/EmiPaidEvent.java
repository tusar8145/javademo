package com.example.demo.payment.log;

import com.example.demo.model.PaymentSource;
import java.math.BigDecimal;
import java.time.LocalDate;

// "Ekta EMI pay hoyeche" khobor. EmiPaymentService pathay.
// Shune duijon: PaymentLogListener (MongoDB log) ar RecentPaymentCache (Redis, 1 din).
public record EmiPaidEvent(
        Long paymentId,
        Long loanId,
        Long userId,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentSource source,
        BigDecimal remainingAfter) {
}
