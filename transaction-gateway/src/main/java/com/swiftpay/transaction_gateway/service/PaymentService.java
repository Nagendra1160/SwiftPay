package com.swiftpay.transaction_gateway.service;

import com.swiftpay.transaction_gateway.dto.PaymentRequest;
import com.swiftpay.transaction_gateway.entity.Payment;
import com.swiftpay.transaction_gateway.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    private final KafkaProducerService kafkaProducerService;

    private final RedisTemplate<String, String> redisTemplate;

    public Payment savePayment(PaymentRequest request) {

        String redisKey = "txn:" + request.getTransactionId();

        String existingTxn = redisTemplate.opsForValue().get(redisKey);

        if (existingTxn != null) {
            throw new RuntimeException("Duplicate transaction detected");
        }

        Payment payment = new Payment();

        payment.setTransactionId(request.getTransactionId());
        payment.setSenderId(request.getSenderId());
        payment.setReceiverId(request.getReceiverId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setStatus("INITIATED");

        Payment savedPayment = paymentRepository.save(payment);

        redisTemplate.opsForValue()
                .set(redisKey, "PROCESSED");

        kafkaProducerService.publishPaymentEvent(savedPayment);

        return savedPayment;
    }
}