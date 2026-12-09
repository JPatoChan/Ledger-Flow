package com.ledgerflow.reconciliation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ReconciliationResultRepository extends JpaRepository<ReconciliationResult, UUID> {
    Page<ReconciliationResult> findByAccountId(UUID accountId, Pageable pageable);
    Page<ReconciliationResult> findByStatus(ReconciliationStatus status, Pageable pageable);
    long countByStatus(ReconciliationStatus status);
    long countByAccountIdAndStatus(UUID accountId, ReconciliationStatus status);
}
