package com.ledgerflow.reconciliation;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "reconciliation_result", indexes = {
    @Index(name = "idx_reconciliation_account", columnList = "account_id"),
    @Index(name = "idx_reconciliation_status", columnList = "status"),
    @Index(name = "idx_reconciliation_created", columnList = "created_at")
})
public class ReconciliationResult {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID accountId;

    @Column(nullable = true)
    private UUID internalTransactionId;

    @Column
    private UUID externalTransactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReconciliationStatus status;

    @Column(nullable = false, length = 500)
    private String explanation;

    @Column
    private BigDecimal discrepancyAmount;

    @Column(length = 3)
    private String discrepancyCurrency;

    @Column
    private LocalDate dateDifference;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column
    private Instant resolvedAt;

    public ReconciliationResult() {
    }

    public ReconciliationResult(UUID accountId, UUID internalTransactionId, 
                               ReconciliationStatus status, String explanation) {
        this.accountId = accountId;
        this.internalTransactionId = internalTransactionId;
        this.status = status;
        this.explanation = explanation;
    }

    public UUID getId() { return id; }
    public UUID getAccountId() { return accountId; }
    public UUID getInternalTransactionId() { return internalTransactionId; }
    public UUID getExternalTransactionId() { return externalTransactionId; }
    public void setExternalTransactionId(UUID id) { this.externalTransactionId = id; }
    public ReconciliationStatus getStatus() { return status; }
    public String getExplanation() { return explanation; }
    public BigDecimal getDiscrepancyAmount() { return discrepancyAmount; }
    public void setDiscrepancyAmount(BigDecimal amount) { this.discrepancyAmount = amount; }
    public String getDiscrepancyCurrency() { return discrepancyCurrency; }
    public void setDiscrepancyCurrency(String currency) { this.discrepancyCurrency = currency; }
    public LocalDate getDateDifference() { return dateDifference; }
    public void setDateDifference(LocalDate date) { this.dateDifference = date; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant instant) { this.resolvedAt = instant; }
}
