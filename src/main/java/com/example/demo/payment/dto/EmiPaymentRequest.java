package com.example.demo.payment.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

// API theke asha data ekhane-i check hoy (@Valid).
// EmiPaymentService o kichu check abar kore, karon Excel import ei class chara sorasori service call kore.
public record EmiPaymentRequest(

        @NotNull(message = "userId is required")
        Long userId,

        @NotNull(message = "amount is required")
        @Positive(message = "amount must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "amount can have at most 10 digits and 2 decimal places")
        BigDecimal amount,

        // na dile ajker date dhora hoy
        @PastOrPresent(message = "paymentDate cannot be in the future")
        LocalDate paymentDate) {
}
