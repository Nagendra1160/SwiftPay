package com.swiftpay.transaction_gateway.exception;

import java.time.LocalDateTime;

/** Standard error body returned to API clients. */
public record ApiError(int status, String error, String message, LocalDateTime timestamp) {
    public static ApiError of(int status, String error, String message) {
        return new ApiError(status, error, message, LocalDateTime.now());
    }
}
