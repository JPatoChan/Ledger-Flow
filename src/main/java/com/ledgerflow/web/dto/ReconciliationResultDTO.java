package com.ledgerflow.web.dto;

import com.ledgerflow.reconciliation.ReconciliationStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class ReconciliationResultDTO {
    public UUID id;
    public UUID accountId;
    public UUID internalTransactionId;
    public UUID externalTransactionId;
    public String status;
    public String explanation;
    public BigDecimal discrepancyAmount;
    public String discrepancyCurrency;
    public LocalDate dateDifference;
    public Instant createdAt;
    public Instant resolvedAt;

    public ReconciliationResultDTO() {}

    public ReconciliationResultDTO(UUID id, UUID accountId, UUID internalTransactionId,
                                  UUID externalTransactionId, ReconciliationStatus status,
                                  String explanation, BigDecimal discrepancyAmount,
                                  String discrepancyCurrency, LocalDate dateDifference,
                                  Instant createdAt, Instant resolvedAt) {
        this.id = id;
        this.accountId = accountId;
        this.internalTransactionId = internalTransactionId;
        this.externalTransactionId = externalTransactionId;
        this.status = status.name();
        this.explanation = explanation;
        this.discrepancyAmount = discrepancyAmount;
        this.discrepancyCurrency = discrepancyCurrency;
        this.dateDifference = dateDifference;
        this.createdAt = createdAt;
        this.resolvedAt = resolvedAt;
    }
}
