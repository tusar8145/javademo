package com.example.demo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Onek loan -> ek user. DB te user_id column hobe, users table er foreign key.
    // LAZY: loan porle user sathe sathe load hoy na, dorkar hole hoy.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Takar jonno BigDecimal: double e 0.1 + 0.2 = 0.30000000000000004 hoy, BigDecimal e hoy na.
    // precision 12, scale 2 -> DB te numeric(12,2), mane doshomik er por 2 ghor.
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;       // mot loan

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal emiAmount;    // protiti EMI te koto

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal paidAmount;   // ekhon porjonto koto shodh hoyeche

    @Enumerated(EnumType.STRING)     // DB te "ACTIVE"/"CLOSED" lekha thakbe, 0/1 na
    @Column(nullable = false, length = 20)
    private LoanStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    // DB te column na, hishab kore ber kori
    public BigDecimal getRemainingAmount() {
        return amount.subtract(paidAmount);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public BigDecimal getEmiAmount() { return emiAmount; }
    public void setEmiAmount(BigDecimal emiAmount) { this.emiAmount = emiAmount; }
    public BigDecimal getPaidAmount() { return paidAmount; }
    public void setPaidAmount(BigDecimal paidAmount) { this.paidAmount = paidAmount; }
    public LoanStatus getStatus() { return status; }
    public void setStatus(LoanStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
