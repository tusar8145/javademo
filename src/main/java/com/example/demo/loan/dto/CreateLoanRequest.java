package com.example.demo.loan.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

// Data thik ache kina (ase kina, 0 er beshi kina) ekhane annotation diye.
// Business niyom (user ase kina, ACTIVE loan ase kina, emi <= amount) LoanService e.
public record CreateLoanRequest(

        @NotNull(message = "userId is required")
        Long userId,

        // @Digits: DB te numeric(12,2), mane doshomik er age max 10 ghor, pore max 2 ghor (1000.50 thik, 1000.505 na)
        @NotNull(message = "amount is required")
        @Positive(message = "amount must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "amount can have at most 10 digits and 2 decimal places")
        BigDecimal amount,

        @NotNull(message = "emiAmount is required")
        @Positive(message = "emiAmount must be greater than 0")
        @Digits(integer = 10, fraction = 2, message = "emiAmount can have at most 10 digits and 2 decimal places")
        BigDecimal emiAmount) {
}
