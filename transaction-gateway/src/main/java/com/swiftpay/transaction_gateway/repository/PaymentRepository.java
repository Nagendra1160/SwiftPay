package com.swiftpay.transaction_gateway.repository;

import com.swiftpay.transaction_gateway.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
}