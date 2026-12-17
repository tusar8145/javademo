package com.example.demo.payment.log;

import com.example.demo.model.PaymentLog;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// PostgreSQL ar MongoDB alada database, duitake ek transaction e rakha jay na.
// Tai PostgreSQL e payment COMMIT howar POR MongoDB te log likhi:
//  - payment rollback hole (jemon import er chunk fail) log hoy-i na, tai vul log thake na
//  - MongoDB bondho thakle payment thik thake, shudhu log miss hoy (warning dekhay)
@Component
public class PaymentLogListener {

    private static final Logger log = LoggerFactory.getLogger(PaymentLogListener.class);

    private final PaymentLogRepository paymentLogRepository;

    public PaymentLogListener(PaymentLogRepository paymentLogRepository) {
        this.paymentLogRepository = paymentLogRepository;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onEmiPaid(EmiPaidEvent event) {
        PaymentLog paymentLog = new PaymentLog();
        paymentLog.setPaymentId(event.paymentId());
        paymentLog.setLoanId(event.loanId());
        paymentLog.setUserId(event.userId());
        paymentLog.setAmount(event.amount());
        paymentLog.setPaymentDate(event.paymentDate().toString());
        paymentLog.setSource(event.source());
        paymentLog.setRemainingAfter(event.remainingAfter());
        paymentLog.setLoggedAt(Instant.now());

        try {
            paymentLogRepository.save(paymentLog);
        } catch (Exception e) {
            log.warn("Could not write payment log to MongoDB for payment {}", event.paymentId(), e);
        }
    }
}
