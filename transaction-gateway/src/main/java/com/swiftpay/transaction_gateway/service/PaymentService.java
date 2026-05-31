package com.swiftpay.transaction_gateway.service;

import com.swiftpay.transaction_gateway.common.RedisKeys;
import com.swiftpay.transaction_gateway.dto.PaymentRequest;
import com.swiftpay.transaction_gateway.entity.Payment;
import com.swiftpay.transaction_gateway.exception.DuplicateTransactionException;
import com.swiftpay.transaction_gateway.exception.InsufficientBalanceException;
import com.swiftpay.transaction_gateway.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final KafkaProducerService kafkaProducerService;
    private final BalanceService balanceService;
    private final org.springframework.data.redis.core.RedisTemplate<String, String> redisTemplate;

    @Transactional
    public Payment savePayment(PaymentRequest request) {

        String idempotencyKey = RedisKeys.idempotencyKey(request.getTransactionId());

        // 1. Idempotency: reject a transactionId already seen within the 24h window.
        Boolean firstSeen = redisTemplate.opsForValue()
                .setIfAbsent(idempotencyKey, "PROCESSED", RedisKeys.IDEMPOTENCY_TTL);
        if (Boolean.FALSE.equals(firstSeen)) {
            throw new DuplicateTransactionException(request.getTransactionId());
        }

        // 2. Balance validation: ensure the sender can cover the transfer.
        BigDecimal available = balanceService.getBalance(request.getSenderId());
        if (available.compareTo(request.getAmount()) < 0) {
            // Release the idempotency marker so the caller can retry once funded.
            redisTemplate.delete(idempotencyKey);
            throw new InsufficientBalanceException(request.getSenderId(), available, request.getAmount());
        }

        // 3. Persist the payment and emit the PaymentInitiated event.
        Payment payment = new Payment();
        payment.setTransactionId(request.getTransactionId());
        payment.setSenderId(request.getSenderId());
        payment.setReceiverId(request.getReceiverId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setStatus("PENDING");

        Payment savedPayment = paymentRepository.save(payment);

        kafkaProducerService.publishPaymentInitiated(savedPayment);

        return savedPayment;
    }
}
