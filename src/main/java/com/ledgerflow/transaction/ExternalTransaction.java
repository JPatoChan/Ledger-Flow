package com.ledgerflow.transaction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import com.ledgerflow.account.Account;

@Entity
@Table(name = "external_transaction", indexes = {
    @Index(name = "idx_external_account", columnList = "account_id"),
    @Index(name = "idx_external_ref", columnList = "statement_ref"),
    @Index(name = "idx_external_date", columnList = "posting_date")
})
public class ExternalTransaction {
    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(length = 50)
    private String statementRef;

    @Column(nullable = false, length = 50)
    private String transactionType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currencyCode;

    @Column(nullable = false)
    private LocalDate postingDate;

    @Column(nullable = false)
    private Instant postingTimestamp;

    @Column(nullable = false, length = 50)
    private String status = "PENDING";

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public ExternalTransaction() {
    }

    public ExternalTransaction(Account account, String statementRef, String transactionType,
                                BigDecimal amount, String currencyCode, LocalDate postingDate,
                                Instant postingTimestamp) {
        this.account = account;
        this.statementRef = statementRef;
        this.transactionType = transactionType;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.postingDate = postingDate;
        this.postingTimestamp = postingTimestamp;
    }

    public UUID getId() {
        return id;
    }

    public Account getAccount() {
        return account;
    }

    public String getStatementRef() {
        return statementRef;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public LocalDate getPostingDate() {
        return postingDate;
    }

    public Instant getPostingTimestamp() {
        return postingTimestamp;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
