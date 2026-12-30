package com.bankflow.corebanking.account.service;

import com.bankflow.corebanking.account.dto.AccountResponse;
import com.bankflow.corebanking.account.dto.CreateAccountRequest;
import com.bankflow.corebanking.account.entity.Account;
import com.bankflow.corebanking.account.entity.AccountStatus;
import com.bankflow.corebanking.account.repository.AccountRepository;
import com.bankflow.corebanking.exception.DuplicateAccountException;
import com.bankflow.corebanking.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private static final String ACCOUNT_PREFIX = "BF";
    private final SecureRandom random = new SecureRandom();
    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public AccountResponse createAccount(Long customerId, CreateAccountRequest request) {
        if (accountRepository.existsByCustomerIdAndAccountType(customerId, request.accountType())) {
            throw new DuplicateAccountException(
                    "Customer already has a " + request.accountType() + " account"
            );
        }

        Account account = Account.builder()
                .accountNumber(generateUniqueAccountNumber())
                .customerId(customerId)
                .accountType(request.accountType())
                .currency("INR")
                .balance(BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();

        return AccountResponse.from(accountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId).stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long accountId, Long customerId) {
        Account account = accountRepository.findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return AccountResponse.from(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getByAccountNumber(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return AccountResponse.from(account);
    }

    private String generateUniqueAccountNumber() {
        String number;
        do {
            long digits = 1_000_000_000L + (Math.abs(random.nextLong()) % 9_000_000_000L);
            number = ACCOUNT_PREFIX + digits;
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }
}
