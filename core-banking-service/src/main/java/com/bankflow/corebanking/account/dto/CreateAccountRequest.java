package com.bankflow.corebanking.account.dto;

import com.bankflow.corebanking.account.entity.AccountType;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotNull(message = "Account type is required")
        AccountType accountType
) {
}
