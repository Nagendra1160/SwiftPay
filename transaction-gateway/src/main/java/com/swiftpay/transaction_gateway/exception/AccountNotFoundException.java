package com.swiftpay.transaction_gateway.exception;

/** Thrown when a referenced account does not exist. */
public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(Long accountId) {
        super("Account not found: " + accountId);
    }
}
