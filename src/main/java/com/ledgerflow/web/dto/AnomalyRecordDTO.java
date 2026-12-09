package com.ledgerflow.web.dto;

import java.time.Instant;
import java.util.UUID;

public class AnomalyRecordDTO {
    public UUID id;
    public UUID transactionId;
    public String ruleId;
    public String severity;
    public String explanation;
    public Instant createdAt;

    public AnomalyRecordDTO() {}

    public AnomalyRecordDTO(UUID id, UUID transactionId, String ruleId, String severity,
                           String explanation, Instant createdAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.ruleId = ruleId;
        this.severity = severity;
        this.explanation = explanation;
        this.createdAt = createdAt;
    }
}
