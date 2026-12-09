package com.ledgerflow.transaction;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.UUID;

public interface InternalTransactionRepository extends JpaRepository<InternalTransaction, UUID> {
    Page<InternalTransaction> findByAccountId(UUID accountId, Pageable pageable);
    long countByStatus(String status);
}
