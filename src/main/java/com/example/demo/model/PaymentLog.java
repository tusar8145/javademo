package com.example.demo.model;

import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

// MongoDB document, JPA entity na. Tai @Entity na, @Document.
// @Id o jakarta.persistence er na, Spring Data er.
// "payment_logs" collection e protiti successful payment er ekta log thake.
@Document(collection = "payment_logs")
public class PaymentLog {

    @Id
    private String id;               // Mongo nije banay (ObjectId)

    private Long paymentId;          // PostgreSQL er emi_payments.id
    private Long loanId;
    private Long userId;
    private BigDecimal amount;
    private String paymentDate;      // "2026-01-05". LocalDate dile Mongo UTC somoy e rakhe (2026-01-04T18:00Z), confusing
    private PaymentSource source;
    private BigDecimal remainingAfter;   // ei payment er por loan e koto baki chilo
    private Instant loggedAt;        // Mongo UTC te rakhe, tai Bangladesh time er cheye 6 ghonta pichone dekhabe

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Long getPaymentId() { return paymentId; }
    public void setPaymentId(Long paymentId) { this.paymentId = paymentId; }
    public Long getLoanId() { return loanId; }
    public void setLoanId(Long loanId) { this.loanId = loanId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }
    public PaymentSource getSource() { return source; }
    public void setSource(PaymentSource source) { this.source = source; }
    public BigDecimal getRemainingAfter() { return remainingAfter; }
    public void setRemainingAfter(BigDecimal remainingAfter) { this.remainingAfter = remainingAfter; }
    public Instant getLoggedAt() { return loggedAt; }
    public void setLoggedAt(Instant loggedAt) { this.loggedAt = loggedAt; }
}
