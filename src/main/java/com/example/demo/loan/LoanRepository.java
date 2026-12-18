package com.example.demo.loan;

import com.example.demo.model.Loan;
import com.example.demo.model.LoanStatus;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // Method er nam theke Spring nije query banay: ... where user.id = ? and status = ?
    boolean existsByUserIdAndStatus(Long userId, LoanStatus status);

    // User er kono loan (ACTIVE ba CLOSED) ase kina. User delete er age dekhi.
    boolean existsByUserId(Long userId);

    // Same query, kintu SELECT ... FOR UPDATE: loan er row lock hoy.
    // Ek loan e ek somoy ekta payment-i cholbe, baki gulo transaction sesh howa porjonto wait korbe.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Loan> findByUserIdAndStatus(Long userId, LoanStatus status);
}
