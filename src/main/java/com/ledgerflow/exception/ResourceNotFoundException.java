package com.ledgerflow.exception;

/**
 * Exception thrown when a transaction resource is not found
 */
public class ResourceNotFoundException extends LedgerFlowException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

}
