package com.bankflow.corebanking.account.dto;

import com.bankflow.corebanking.account.entity.Account;
import com.bankflow.corebanking.account.entity.AccountStatus;
import com.bankflow.corebanking.account.entity.AccountType;

import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        Long customerId,
        AccountType accountType,
        String currency,
        BigDecimal balance,
        AccountStatus status
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getCustomerId(),
                account.getAccountType(),
                account.getCurrency(),
                account.getBalance(),
                account.getStatus()
        );
    }
}
