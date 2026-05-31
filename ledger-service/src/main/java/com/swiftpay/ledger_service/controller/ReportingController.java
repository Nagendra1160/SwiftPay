package com.swiftpay.ledger_service.controller;

import com.swiftpay.ledger_service.entity.Account;
import com.swiftpay.ledger_service.entity.LedgerTransaction;
import com.swiftpay.ledger_service.repository.AccountRepository;
import com.swiftpay.ledger_service.repository.LedgerTransactionRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Reporting / query side of the ledger: transaction history and balances. */
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Reporting", description = "Query transaction history and account balances")
public class ReportingController {

    private final LedgerTransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    @Operation(summary = "List all processed transactions")
    @GetMapping("/transactions")
    public List<LedgerTransaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @Operation(summary = "Fetch a single transaction by its transactionId")
    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<LedgerTransaction> byTransactionId(@PathVariable String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Transaction history for an account (as sender or receiver)")
    @GetMapping("/accounts/{accountId}/transactions")
    public List<LedgerTransaction> accountHistory(@PathVariable Long accountId) {
        return transactionRepository
                .findBySenderIdOrReceiverIdOrderByProcessedAtDesc(accountId, accountId);
    }

    @Operation(summary = "Current balance for an account")
    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<Account> account(@PathVariable Long accountId) {
        return accountRepository.findById(accountId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
