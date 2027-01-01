package com.bankflow.corebanking.ledger.controller;

import com.bankflow.corebanking.ledger.entity.LedgerEntry;
import com.bankflow.corebanking.ledger.service.LedgerService;
import com.bankflow.corebanking.security.AuthenticatedUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<LedgerEntry>> getEntriesByAccount(
            @PathVariable Long accountId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(ledgerService.getEntriesByAccount(accountId, user.userId()));
    }

    @GetMapping("/account/{accountId}/balance")
    public ResponseEntity<Map<String, Object>> getLedgerBalance(
            @PathVariable Long accountId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        BigDecimal balance = ledgerService.calculateBalance(accountId, user.userId());
        return ResponseEntity.ok(Map.of("accountId", accountId, "ledgerBalance", balance, "currency", "INR"));
    }

    @GetMapping("/transfer/{transferId}")
    public ResponseEntity<List<LedgerEntry>> getEntriesByTransfer(
            @PathVariable Long transferId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(ledgerService.getEntriesByTransfer(transferId, user.userId()));
    }
}
