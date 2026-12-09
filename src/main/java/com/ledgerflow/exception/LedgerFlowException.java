package com.ledgerflow.exception;

/**
 * Base exception for Ledger-Flow application
 */
public class LedgerFlowException extends RuntimeException {

    public LedgerFlowException(String message) {
        super(message);
    }

    public LedgerFlowException(String message, Throwable cause) {
        super(message, cause);
    }

}
