package com.bankflow.corebanking.ledger.service;

import com.bankflow.corebanking.ledger.entity.LedgerEntry;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public interface LedgerService {

    void recordTransfer(
            @NotNull(message = "Transfer ID is required") Long transferId,
            @NotNull(message = "Debit account ID is required") Long fromAccountId,
            @NotNull(message = "Credit account ID is required") Long toAccountId,
            @NotNull(message = "Ledger amount is required")
            @DecimalMin(value = "0.01", message = "Ledger amount must be greater than zero") BigDecimal amount
    );

    List<LedgerEntry> getEntriesByAccount(Long accountId, Long customerId);

    List<LedgerEntry> getEntriesByTransfer(Long transferId, Long customerId);

    BigDecimal calculateBalance(Long accountId, Long customerId);
}
