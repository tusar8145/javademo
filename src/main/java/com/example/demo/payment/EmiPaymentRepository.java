package com.example.demo.payment;

import com.example.demo.model.EmiPayment;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmiPaymentRepository extends JpaRepository<EmiPayment, Long> {

    // Ei loan e ei date e age payment hoyeche kina
    boolean existsByLoanIdAndPaymentDate(Long loanId, LocalDate paymentDate);

    // Pageable dile Spring 2 ta query chalay: ek page er data (LIMIT/OFFSET) ar mot koto ta (COUNT)
    Page<EmiPayment> findByLoanId(Long loanId, Pageable pageable);
}
