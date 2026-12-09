package com.ledgerflow.anomaly;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface AnomalyRecordRepository extends JpaRepository<AnomalyRecord, UUID> {
    Page<AnomalyRecord> findByTransactionId(UUID transactionId, Pageable pageable);
    Page<AnomalyRecord> findBySeverity(AnomalySeverity severity, Pageable pageable);
    Page<AnomalyRecord> findByRuleId(String ruleId, Pageable pageable);
    long countBySeverity(AnomalySeverity severity);
    long countByRuleId(String ruleId);
    boolean existsByTransactionIdAndRuleId(UUID transactionId, String ruleId);
}
