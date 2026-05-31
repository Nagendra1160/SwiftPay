package com.swiftpay.ledger_service.repository;

import com.swiftpay.ledger_service.entity.LedgerTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerTransactionRepository extends JpaRepository<LedgerTransaction, Long> {

    boolean existsByTransactionId(String transactionId);

    Optional<LedgerTransaction> findByTransactionId(String transactionId);

    List<LedgerTransaction> findBySenderIdOrReceiverIdOrderByProcessedAtDesc(Long senderId, Long receiverId);
}
