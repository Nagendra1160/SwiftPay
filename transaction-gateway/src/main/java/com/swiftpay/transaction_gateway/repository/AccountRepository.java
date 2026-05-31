package com.swiftpay.transaction_gateway.repository;

import com.swiftpay.transaction_gateway.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
