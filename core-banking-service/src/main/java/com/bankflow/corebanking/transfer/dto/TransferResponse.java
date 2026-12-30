package com.bankflow.corebanking.transfer.dto;

import com.bankflow.corebanking.transfer.entity.Transfer;
import com.bankflow.corebanking.transfer.entity.TransferStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record TransferResponse(
        Long id,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount,
        TransferStatus status,
        String idempotencyKey,
        Instant createdAt
) {
    public static TransferResponse from(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromAccountId(),
                transfer.getToAccountId(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getIdempotencyKey(),
                transfer.getCreatedAt()
        );
    }
}
