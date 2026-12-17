package com.example.demo.loan.dto;

import java.math.BigDecimal;

public record CreateLoanRequest(Long userId, BigDecimal amount, BigDecimal emiAmount) {
}
