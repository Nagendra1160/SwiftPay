package com.swiftpay.transaction_gateway.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {

    @NotBlank(message = "is required")
    private String transactionId;

    @NotNull(message = "is required")
    private Long senderId;

    @NotNull(message = "is required")
    private Long receiverId;

    @NotNull(message = "is required")
    @DecimalMin(value = "0.01", message = "must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "is required")
    private String currency;
}
