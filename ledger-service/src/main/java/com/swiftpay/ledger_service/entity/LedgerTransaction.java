package com.swiftpay.ledger_service.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Immutable record of a processed transfer, written by the ledger consumer.
 * Backs the reporting / transaction-history endpoints.
 */
@Entity
@Table(name = "ledger_transactions",
        uniqueConstraints = @UniqueConstraint(columnNames = "transactionId"))
@Data
public class LedgerTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String transactionId;

    private Long senderId;
    private Long receiverId;
    private BigDecimal amount;
    private String currency;

    /** COMPLETED or FAILED. */
    private String status;

    /** Failure reason when status == FAILED. */
    private String reason;

    private LocalDateTime processedAt = LocalDateTime.now();
}
