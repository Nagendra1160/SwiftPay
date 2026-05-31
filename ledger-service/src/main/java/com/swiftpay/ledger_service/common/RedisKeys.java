package com.swiftpay.ledger_service.common;

/** Redis key helpers shared with the gateway's balance cache. */
public final class RedisKeys {

    private RedisKeys() {
    }

    private static final String BALANCE_PREFIX = "balance:";

    public static String balanceKey(Long accountId) {
        return BALANCE_PREFIX + accountId;
    }
}
