package com.example.demo.loan;

import com.example.demo.loan.dto.CreateLoanRequest;
import com.example.demo.loan.dto.LoanResponse;
import com.example.demo.model.Loan;
import com.example.demo.model.LoanStatus;
import com.example.demo.model.User;
import com.example.demo.user.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final UserRepository userRepository;

    public LoanService(LoanRepository loanRepository, UserRepository userRepository) {
        this.loanRepository = loanRepository;
        this.userRepository = userRepository;
    }

    // Rule: ek user er ek somoy ekta-i ACTIVE loan. Loan CLOSED hole notun loan nite pare.
    // userId/amount/emiAmount ase kina, 0 er beshi kina: CreateLoanRequest er annotation e (@Valid) age-i check hoy.
    @Transactional
    public LoanResponse createLoan(CreateLoanRequest request) {
        BigDecimal amount = request.amount().setScale(2);       // 1000 -> 1000.00
        BigDecimal emiAmount = request.emiAmount().setScale(2);
        // Duita field mile niyom, tai annotation e na, ekhane
        if (emiAmount.compareTo(amount) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "emiAmount cannot be greater than amount");
        }

        // User er row lock (FOR UPDATE), jate ek sathe duita request duita loan na banay
        User user = userRepository.findByIdForUpdate(request.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "User " + request.userId() + " not found"));

        if (loanRepository.existsByUserIdAndStatus(user.getId(), LoanStatus.ACTIVE)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "User " + user.getId() + " already has an active loan");
        }

        Loan loan = new Loan();
        loan.setUser(user);
        loan.setAmount(amount);
        loan.setEmiAmount(emiAmount);
        loan.setPaidAmount(BigDecimal.ZERO.setScale(2));
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setCreatedAt(LocalDateTime.now());
        return LoanResponse.from(loanRepository.save(loan));
    }

    @Transactional(readOnly = true)
    public LoanResponse getLoan(Long id) {
        return loanRepository.findById(id)
                .map(LoanResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Loan " + id + " not found"));
    }
}
