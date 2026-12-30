package com.bankflow.corebanking.account.service;

import com.bankflow.corebanking.account.dto.AccountResponse;
import com.bankflow.corebanking.account.dto.CreateAccountRequest;

import java.util.List;

public interface AccountService {

    AccountResponse createAccount(Long customerId, CreateAccountRequest request);

    List<AccountResponse> getAccountsByCustomer(Long customerId);

    AccountResponse getAccountById(Long accountId, Long customerId);

    AccountResponse getByAccountNumber(String accountNumber);
}
