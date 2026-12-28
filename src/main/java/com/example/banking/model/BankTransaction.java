package com.example.banking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bank_transactions")
public class BankTransaction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private String description;
    @Column(precision = 15, scale = 2)
    private BigDecimal amount;
    private LocalDateTime createdAt = LocalDateTime.now();
    private Long accountId;

    public BankTransaction() {}
    public BankTransaction(String type, String description, BigDecimal amount, Long accountId) {
        this.type = type; this.description = description; this.amount = amount; this.accountId = accountId;
    }
    public Long getId() { return id; }
    public String getType() { return type; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Long getAccountId() { return accountId; }
}
