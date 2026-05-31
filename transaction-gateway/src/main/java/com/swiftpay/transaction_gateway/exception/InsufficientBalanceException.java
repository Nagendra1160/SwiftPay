package com.swiftpay.transaction_gateway.exception;

import java.math.BigDecimal;

/** Thrown when the sender does not have enough balance to cover the transfer. */
public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(Long senderId, BigDecimal available, BigDecimal requested) {
        super("Insufficient balance for account " + senderId
                + ": available=" + available + ", requested=" + requested);
    }
}
