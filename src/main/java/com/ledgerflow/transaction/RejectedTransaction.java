package com.ledgerflow.transaction;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rejected_transaction", indexes = {
    @Index(name = "idx_rejected_source", columnList = "source_type"),
    @Index(name = "idx_rejected_batch", columnList = "batch_id")
})
public class RejectedTransaction {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, length = 50)
    private String sourceType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String recordData;

    @Column(nullable = false, length = 500)
    private String rejectionReason;

    @Column
    private UUID batchId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public RejectedTransaction() {
    }

    public RejectedTransaction(String sourceType, String recordData, String rejectionReason) {
        this.sourceType = sourceType;
        this.recordData = recordData;
        this.rejectionReason = rejectionReason;
    }

    public UUID getId() {
        return id;
    }

    public String getSourceType() {
        return sourceType;
    }

    public String getRecordData() {
        return recordData;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public UUID getBatchId() {
        return batchId;
    }

    public void setBatchId(UUID batchId) {
        this.batchId = batchId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
