package com.example.demo.loan.dto;

import com.example.demo.model.Loan;
import com.example.demo.model.LoanStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LoanResponse(
        Long id,
        Long userId,
        BigDecimal amount,
        BigDecimal emiAmount,
        BigDecimal paidAmount,
        BigDecimal remainingAmount,
        LoanStatus status,
        LocalDateTime createdAt) {

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getUser().getId(),
                loan.getAmount(),
                loan.getEmiAmount(),
                loan.getPaidAmount(),
                loan.getRemainingAmount(),
                loan.getStatus(),
                loan.getCreatedAt());
    }
}
