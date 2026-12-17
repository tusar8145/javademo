package com.example.demo.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// paymentDate na dile ajker date dhora hoy
public record EmiPaymentRequest(Long userId, BigDecimal amount, LocalDate paymentDate) {
}
