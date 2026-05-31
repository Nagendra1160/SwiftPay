package com.swiftpay.transaction_gateway.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.math.BigDecimal;

/**
 * Read-only view of the {@code accounts} table owned by the ledger service.
 * The gateway only reads balances here to validate transfers; the ledger is the
 * sole writer.
 */
@Entity
@Table(name = "accounts")
@Data
public class Account {

    @Id
    private Long accountId;

    private BigDecimal balance;
}
