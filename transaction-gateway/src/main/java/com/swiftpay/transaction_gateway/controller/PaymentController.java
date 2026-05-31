package com.swiftpay.transaction_gateway.controller;

import com.swiftpay.transaction_gateway.dto.PaymentRequest;
import com.swiftpay.transaction_gateway.entity.Payment;
import com.swiftpay.transaction_gateway.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Initiate and track payments")
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Initiate a payment",
            description = "Validates idempotency and sender balance, persists the payment "
                    + "and asynchronously publishes a PaymentInitiated event.")
    @PostMapping
    public ResponseEntity<Payment> createPayment(@Valid @RequestBody PaymentRequest request) {
        Payment payment = paymentService.savePayment(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(payment);
    }
}
