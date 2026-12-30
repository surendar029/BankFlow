package com.bankflow.corebanking.transfer.controller;

import com.bankflow.corebanking.transfer.dto.DepositRequest;
import com.bankflow.corebanking.transfer.dto.TransferRequest;
import com.bankflow.corebanking.transfer.dto.TransferResponse;
import com.bankflow.corebanking.transfer.service.TransferService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransferResponse> deposit(@Valid @RequestBody DepositRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.deposit(request));
    }

    @PostMapping
    public ResponseEntity<TransferResponse> transfer(
            @RequestHeader("X-Customer-Id") Long customerId,
            @Valid @RequestBody TransferRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.transfer(customerId, request));
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponse> getTransferById(@PathVariable Long transferId) {
        return ResponseEntity.ok(transferService.getTransferById(transferId));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransferResponse>> getTransfersByAccount(
            @PathVariable Long accountId,
            @RequestHeader("X-Customer-Id") Long customerId
    ) {
        return ResponseEntity.ok(transferService.getTransfersByAccount(accountId, customerId));
    }
}
