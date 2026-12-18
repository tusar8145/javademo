package com.example.demo.payment;

import com.example.demo.common.PageResponse;
import com.example.demo.loan.LoanRepository;
import com.example.demo.model.EmiPayment;
import com.example.demo.model.Loan;
import com.example.demo.model.LoanStatus;
import com.example.demo.model.PaymentSource;
import com.example.demo.payment.dto.EmiPaymentResponse;
import com.example.demo.payment.log.EmiPaidEvent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmiPaymentService {

    private final LoanRepository loanRepository;
    private final EmiPaymentRepository paymentRepository;
    private final ApplicationEventPublisher events;

    public EmiPaymentService(LoanRepository loanRepository, EmiPaymentRepository paymentRepository,
                             ApplicationEventPublisher events) {
        this.loanRepository = loanRepository;
        this.paymentRepository = paymentRepository;
        this.events = events;
    }

    // API ar Excel import duijon-i ei method diye EMI pay kore, tai sob rule ek jaygay.
    @Transactional
    public EmiPaymentResponse payEmi(Long userId, BigDecimal amount, LocalDate paymentDate, PaymentSource source) {
        if (userId == null) {
            throw reject(HttpStatus.BAD_REQUEST, "userId is required");
        }
        if (amount == null || amount.signum() <= 0) {
            throw reject(HttpStatus.BAD_REQUEST, "amount must be greater than 0");
        }
        LocalDate date = paymentDate != null ? paymentDate : LocalDate.now();
        if (date.isAfter(LocalDate.now())) {
            throw reject(HttpStatus.BAD_REQUEST, "paymentDate cannot be in the future");
        }

        // 1. User er ACTIVE loan khuji ar row ta lock kori (SELECT ... FOR UPDATE).
        //    Ei loan e onno keu (API ba import) pay korte chaile amader kaj sesh howa porjonto wait korbe.
        Loan loan = loanRepository.findByUserIdAndStatus(userId, LoanStatus.ACTIVE)
                .orElseThrow(() -> reject(HttpStatus.NOT_FOUND, "User " + userId + " has no active loan"));

        // 2. Duplicate: ei loan e ei date e age pay hoyeche?
        //    Lock er karone ek sathe duita request ashleo duijon-i "pay hoyni" dekhte pare na.
        if (paymentRepository.existsByLoanIdAndPaymentDate(loan.getId(), date)) {
            throw reject(HttpStatus.CONFLICT, "EMI for loan " + loan.getId() + " is already paid on " + date);
        }

        // 3. Amount: EMI amount. Shesh kisti te baki taka EMI er cheye kom hole, baki taka-tai.
        BigDecimal expected = loan.getEmiAmount().min(loan.getRemainingAmount());
        if (amount.compareTo(expected) != 0) {   // equals() na: 1000 ar 1000.00 equals e alada
            throw reject(HttpStatus.BAD_REQUEST, "EMI amount must be " + expected);
        }

        // 4. Payment save + loan update
        EmiPayment payment = new EmiPayment();
        payment.setLoan(loan);
        payment.setAmount(expected);
        payment.setPaymentDate(date);
        payment.setSource(source);
        payment.setCreatedAt(LocalDateTime.now());
        paymentRepository.save(payment);

        loan.setPaidAmount(loan.getPaidAmount().add(expected));
        if (loan.getRemainingAmount().signum() == 0) {
            loan.setStatus(LoanStatus.CLOSED);
        }
        // loanRepository.save(loan) lage na: transaction sesh e Hibernate nije UPDATE kore ("dirty checking")

        // 5. Commit er por MongoDB te log hobe (PaymentLogListener dekhun)
        events.publishEvent(new EmiPaidEvent(payment.getId(), loan.getId(), userId, expected, date, source,
                loan.getRemainingAmount()));

        return EmiPaymentResponse.from(payment);
    }

    // Purono payment age. Ek date e ekta-i payment, tobu id o dilam jate order kokhono na bodlay.
    @Transactional(readOnly = true)
    public PageResponse<EmiPaymentResponse> findByLoan(Long loanId, int page, int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by("paymentDate", "id"));
        return PageResponse.from(paymentRepository.findByLoanId(loanId, pageRequest).map(EmiPaymentResponse::from));
    }

    private static EmiPaymentRejectedException reject(HttpStatus status, String reason) {
        return new EmiPaymentRejectedException(status, reason);
    }
}
