package com.swiftpay.ledger_service.service;

import com.swiftpay.ledger_service.common.RedisKeys;
import com.swiftpay.ledger_service.dto.PaymentInitiatedEvent;
import com.swiftpay.ledger_service.dto.PaymentResultEvent;
import com.swiftpay.ledger_service.entity.LedgerTransaction;
import com.swiftpay.ledger_service.repository.AccountRepository;
import com.swiftpay.ledger_service.repository.LedgerTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LedgerService {

    private final AccountRepository accountRepository;
    private final LedgerTransactionRepository transactionRepository;
    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Atomically debits the sender and credits the receiver, recording the
     * outcome. All money movement happens inside one transaction; business
     * failures (insufficient funds, unknown account) leave balances untouched.
     *
     * @return the result event to be published after commit.
     */
    @Transactional
    public PaymentResultEvent process(PaymentInitiatedEvent event) {
        String txnId = event.transactionId();

        // Idempotent consumer: a re-delivered event must not move money twice.
        var existing = transactionRepository.findByTransactionId(txnId);
        if (existing.isPresent()) {
            LedgerTransaction t = existing.get();
            log.info("Transaction {} already processed with status {}; skipping", txnId, t.getStatus());
            return new PaymentResultEvent(txnId, t.getStatus(), t.getReason(), t.getAmount(), t.getCurrency());
        }

        if (!accountRepository.existsById(event.senderId())) {
            return recordAndBuild(event, "FAILED", "Unknown sender account " + event.senderId());
        }
        if (!accountRepository.existsById(event.receiverId())) {
            return recordAndBuild(event, "FAILED", "Unknown receiver account " + event.receiverId());
        }

        // Atomic, guarded debit: 0 rows means insufficient funds.
        int debited = accountRepository.debit(event.senderId(), event.amount());
        if (debited == 0) {
            return recordAndBuild(event, "FAILED", "Insufficient balance in account " + event.senderId());
        }

        accountRepository.credit(event.receiverId(), event.amount());

        evictBalanceCache(event.senderId());
        evictBalanceCache(event.receiverId());

        log.info("Transfer COMPLETED: txnId={} {} -> {} amount={}",
                txnId, event.senderId(), event.receiverId(), event.amount());
        return recordAndBuild(event, "COMPLETED", null);
    }

    private PaymentResultEvent recordAndBuild(PaymentInitiatedEvent event, String status, String reason) {
        LedgerTransaction txn = new LedgerTransaction();
        txn.setTransactionId(event.transactionId());
        txn.setSenderId(event.senderId());
        txn.setReceiverId(event.receiverId());
        txn.setAmount(event.amount());
        txn.setCurrency(event.currency());
        txn.setStatus(status);
        txn.setReason(reason);
        transactionRepository.save(txn);

        if ("FAILED".equals(status)) {
            log.warn("Transfer FAILED: txnId={} reason={}", event.transactionId(), reason);
        }
        return new PaymentResultEvent(event.transactionId(), status, reason, event.amount(), event.currency());
    }

    private void evictBalanceCache(Long accountId) {
        redisTemplate.delete(RedisKeys.balanceKey(accountId));
    }
}
