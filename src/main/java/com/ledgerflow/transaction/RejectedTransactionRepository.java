package com.ledgerflow.transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RejectedTransactionRepository extends JpaRepository<RejectedTransaction, UUID> {
    long countBySourceType(String sourceType);
}
