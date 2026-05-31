package com.swiftpay.transaction_gateway.exception;

/** Thrown when a transactionId has already been processed within the idempotency window. */
public class DuplicateTransactionException extends RuntimeException {
    public DuplicateTransactionException(String transactionId) {
        super("Duplicate transaction detected: " + transactionId);
    }
}
