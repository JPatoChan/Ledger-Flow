package com.ledgerflow.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface ExternalTransactionRepository extends JpaRepository<ExternalTransaction, UUID> {
    Page<ExternalTransaction> findByAccountId(UUID accountId, Pageable pageable);
    long countByStatus(String status);
}
