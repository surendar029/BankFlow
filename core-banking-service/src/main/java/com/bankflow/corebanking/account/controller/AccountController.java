package com.bankflow.corebanking.account.controller;

import com.bankflow.corebanking.account.dto.AccountResponse;
import com.bankflow.corebanking.account.dto.CreateAccountRequest;
import com.bankflow.corebanking.account.service.AccountService;
import com.bankflow.corebanking.client.CustomerServiceClient;
import com.bankflow.corebanking.security.AuthenticatedUser;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;
    private final CustomerServiceClient customerServiceClient;

    public AccountController(AccountService accountService, CustomerServiceClient customerServiceClient) {
        this.accountService = accountService;
        this.customerServiceClient = customerServiceClient;
    }

    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader,
            @Valid @RequestBody CreateAccountRequest request
    ) {
        customerServiceClient.verifyCustomerKyc(authorizationHeader);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(user.userId(), request));
    }

    @GetMapping
    public ResponseEntity<List<AccountResponse>> getMyAccounts(
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(accountService.getAccountsByCustomer(user.userId()));
    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponse> getAccountById(
            @PathVariable Long accountId,
            @AuthenticationPrincipal AuthenticatedUser user
    ) {
        return ResponseEntity.ok(accountService.getAccountById(accountId, user.userId()));
    }

    @GetMapping("/number/{accountNumber}")
    public ResponseEntity<AccountResponse> getByAccountNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getByAccountNumber(accountNumber));
    }
}
