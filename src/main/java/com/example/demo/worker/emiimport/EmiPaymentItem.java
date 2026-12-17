package com.example.demo.worker.emiimport;

import java.math.BigDecimal;
import java.time.LocalDate;

// Processor er por: text theke asol type e convert kora row, writer e jay
public record EmiPaymentItem(int rowNum, long userId, BigDecimal amount, LocalDate paymentDate) {
}
