package com.bankflow.corebanking.transfer.controller;

import com.bankflow.corebanking.security.AuthenticatedUser;
import com.bankflow.corebanking.transfer.dto.DepositRequest;
import com.bankflow.corebanking.transfer.dto.TransferRequest;
import com.bankflow.corebanking.transfer.dto.TransferResponse;
import com.bankflow.corebanking.transfer.service.TransferService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(value = "X-Client-Ip", required = false) String clientIp,
            HttpServletRequest httpRequest,
            @Valid @RequestBody TransferRequest request
    ) {
        String resolvedIp = (clientIp != null && !clientIp.isBlank())
                ? clientIp.trim()
                : httpRequest.getRemoteAddr();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.transfer(user.userId(), user.userCreatedAt(), resolvedIp, request));
    }

    @GetMapping("/{transferId}")
    public ResponseEntity<TransferResponse> getTransferById(
            @PathVariable Long transferId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(transferService.getTransferById(transferId, user.userId()));
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransferResponse>> getTransfersByAccount(
            @PathVariable Long accountId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(transferService.getTransfersByAccount(accountId, user.userId()));
    }
}
