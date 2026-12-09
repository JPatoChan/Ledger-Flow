package com.ledgerflow.transaction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class TransactionEntity {
    @Id
    private UUID id;
    @Column(name = "account_id", nullable = false, length = 64)
    private String accountId;
    @Column(name = "booked_on", nullable = false)
    private LocalDate bookedOn;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, length = 3)
    private String currency;

    protected TransactionEntity() {
    }

    public UUID getId() { return id; }
    public String getAccountId() { return accountId; }
    public LocalDate getBookedOn() { return bookedOn; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
}
