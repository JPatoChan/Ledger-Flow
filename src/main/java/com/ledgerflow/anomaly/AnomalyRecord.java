package com.ledgerflow.anomaly;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "anomaly_record", indexes = {
    @Index(name = "idx_anomaly_transaction", columnList = "transaction_id"),
    @Index(name = "idx_anomaly_severity", columnList = "severity"),
    @Index(name = "idx_anomaly_created", columnList = "created_at")
})
public class AnomalyRecord {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID transactionId;

    @Column(nullable = false, length = 50)
    private String ruleId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AnomalySeverity severity;

    @Column(nullable = false, length = 500)
    private String explanation;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public AnomalyRecord() {
    }

    public AnomalyRecord(UUID transactionId, String ruleId, AnomalySeverity severity, String explanation) {
        this.transactionId = transactionId;
        this.ruleId = ruleId;
        this.severity = severity;
        this.explanation = explanation;
    }

    public UUID getId() { return id; }
    public UUID getTransactionId() { return transactionId; }
    public String getRuleId() { return ruleId; }
    public AnomalySeverity getSeverity() { return severity; }
    public String getExplanation() { return explanation; }
    public Instant getCreatedAt() { return createdAt; }
}
