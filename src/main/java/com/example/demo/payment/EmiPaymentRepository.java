package com.example.demo.payment;

import com.example.demo.model.EmiPayment;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmiPaymentRepository extends JpaRepository<EmiPayment, Long> {

    // Ei loan e ei date e age payment hoyeche kina
    boolean existsByLoanIdAndPaymentDate(Long loanId, LocalDate paymentDate);

    List<EmiPayment> findByLoanIdOrderByPaymentDateAsc(Long loanId);
}
