package com.swiftpay.ledger_service.repository;

import com.swiftpay.ledger_service.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface AccountRepository extends JpaRepository<Account, Long> {

    /**
     * Atomic, race-safe debit. The {@code balance >= :amount} guard means the
     * row is only updated when funds are sufficient; returns the number of rows
     * affected (1 = debited, 0 = insufficient funds or missing account).
     */
    @Modifying
    @Query("update Account a set a.balance = a.balance - :amount "
            + "where a.accountId = :accountId and a.balance >= :amount")
    int debit(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);

    /** Atomic credit; returns rows affected (0 = missing account). */
    @Modifying
    @Query("update Account a set a.balance = a.balance + :amount where a.accountId = :accountId")
    int credit(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);
}
