package com.bankflow.corebanking.transfer.service;

import com.bankflow.corebanking.transfer.dto.DepositRequest;
import com.bankflow.corebanking.transfer.dto.TransferRequest;
import com.bankflow.corebanking.transfer.dto.TransferResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;

public interface TransferService {

    TransferResponse deposit(
            @NotNull(message = "Deposit request is required") @Valid DepositRequest request
    );

    TransferResponse transfer(
            @NotNull(message = "Customer ID is required") Long customerId,
            Instant userCreatedAt,
            String clientIp,
            @NotNull(message = "Transfer request is required") @Valid TransferRequest request
    );

    TransferResponse getTransferById(
            @NotNull(message = "Transfer ID is required") Long transferId,
            @NotNull(message = "Customer ID is required") Long customerId
    );

    List<TransferResponse> getTransfersByAccount(
            @NotNull(message = "Account ID is required") Long accountId,
            @NotNull(message = "Customer ID is required") Long customerId
    );
}
