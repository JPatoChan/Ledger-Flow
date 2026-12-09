package com.ledgerflow.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TransactionRecord(UUID id, String accountId, LocalDate bookedOn, BigDecimal amount, String currency) {
}
