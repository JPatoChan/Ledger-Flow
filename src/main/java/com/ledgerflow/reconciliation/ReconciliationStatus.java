package com.ledgerflow.reconciliation;

public enum ReconciliationStatus {
    MATCHED,
    AMOUNT_MISMATCH,
    CURRENCY_MISMATCH,
    MISSING_EXTERNAL,
    MISSING_INTERNAL,
    DUPLICATE,
    DATE_MISMATCH
}
