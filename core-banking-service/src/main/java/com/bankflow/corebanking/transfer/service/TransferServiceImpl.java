package com.bankflow.corebanking.transfer.service;

import com.bankflow.corebanking.account.entity.Account;
import com.bankflow.corebanking.account.entity.AccountStatus;
import com.bankflow.corebanking.account.entity.AccountType;
import com.bankflow.corebanking.account.repository.AccountRepository;
import com.bankflow.corebanking.exception.BadRequestException;
import com.bankflow.corebanking.exception.ResourceNotFoundException;
import com.bankflow.corebanking.ledger.service.LedgerService;
import com.bankflow.corebanking.transfer.dto.DepositRequest;
import com.bankflow.corebanking.transfer.dto.TransferRequest;
import com.bankflow.corebanking.transfer.dto.TransferResponse;
import com.bankflow.corebanking.transfer.entity.Transfer;
import com.bankflow.corebanking.transfer.entity.TransferStatus;
import com.bankflow.corebanking.transfer.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@Validated
public class TransferServiceImpl implements TransferService {

    private static final String SYSTEM_CASH_ACCOUNT_NUMBER = "BF-SYSTEM-CASH";

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final LedgerService ledgerService;

    public TransferServiceImpl(
            AccountRepository accountRepository,
            TransferRepository transferRepository,
            LedgerService ledgerService
    ) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.ledgerService = ledgerService;
    }

    @Override
    @Transactional
    public TransferResponse deposit(DepositRequest request) {
        String idempotencyKey = request.idempotencyKey().trim();
        Optional<Transfer> existing = transferRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return TransferResponse.from(existing.get());
        }

        String targetNumber = request.accountNumber().trim();
        if (SYSTEM_CASH_ACCOUNT_NUMBER.equals(targetNumber)) {
            throw new BadRequestException("Cannot deposit directly into system cash account");
        }

        // Ensure the BankFlow system settlement account exists for double-entry bookkeeping
        Account systemAccount = getOrCreateSystemCashAccount();
        Account target = lockAccount(targetNumber);

        if (target.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Target account is not active");
        }

        BigDecimal amount = request.amount();
        Transfer transfer = Transfer.builder()
                .fromAccountId(systemAccount.getId())
                .toAccountId(target.getId())
                .amount(amount)
                .status(TransferStatus.COMPLETED)
                .idempotencyKey(idempotencyKey)
                .build();
        Transfer saved = transferRepository.save(transfer);

        ledgerService.recordTransfer(saved.getId(), systemAccount.getId(), target.getId(), amount);

        systemAccount.setBalance(systemAccount.getBalance().subtract(amount));
        target.setBalance(target.getBalance().add(amount));
        accountRepository.saveAll(List.of(systemAccount, target));

        return TransferResponse.from(saved);
    }

    @Override
    @Transactional
    public TransferResponse transfer(Long customerId, TransferRequest request) {
        String idempotencyKey = request.idempotencyKey().trim();
        Optional<Transfer> existing = transferRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return TransferResponse.from(existing.get());
        }

        String fromNumber = request.fromAccountNumber().trim();
        String toNumber = request.toAccountNumber().trim();
        if (fromNumber.equals(toNumber)) {
            throw new BadRequestException("Sender and receiver accounts must be different");
        }

        // Lock both accounts in a consistent order to prevent deadlocks
        String firstKey = fromNumber.compareTo(toNumber) < 0 ? fromNumber : toNumber;
        String secondKey = fromNumber.compareTo(toNumber) < 0 ? toNumber : fromNumber;

        Account first = lockAccount(firstKey);
        Account second = lockAccount(secondKey);

        Account from = fromNumber.equals(first.getAccountNumber()) ? first : second;
        Account to = toNumber.equals(first.getAccountNumber()) ? first : second;

        if (!from.getCustomerId().equals(customerId)) {
            throw new BadRequestException("You do not own the sender account");
        }
        if (from.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Sender account is not active");
        }
        if (to.getStatus() != AccountStatus.ACTIVE) {
            throw new BadRequestException("Receiver account is not active");
        }

        BigDecimal amount = request.amount();
        if (from.getBalance().compareTo(amount) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        Transfer transfer = Transfer.builder()
                .fromAccountId(from.getId())
                .toAccountId(to.getId())
                .amount(amount)
                .status(TransferStatus.COMPLETED)
                .idempotencyKey(idempotencyKey)
                .build();
        Transfer saved = transferRepository.save(transfer);

        // Record immutable double-entry DEBIT + CREDIT rows
        ledgerService.recordTransfer(saved.getId(), from.getId(), to.getId(), amount);

        // Update cached account balances in the same transaction
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.saveAll(List.of(from, to));

        return TransferResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public TransferResponse getTransferById(Long transferId) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer not found"));
        return TransferResponse.from(transfer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TransferResponse> getTransfersByAccount(Long accountId, Long customerId) {
        accountRepository.findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return transferRepository.findByFromAccountIdOrToAccountIdOrderByCreatedAtDesc(accountId, accountId).stream()
                .map(TransferResponse::from)
                .toList();
    }

    private Account lockAccount(String accountNumber) {
        return accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountNumber));
    }

    private Account getOrCreateSystemCashAccount() {
        return accountRepository.findByAccountNumberForUpdate(SYSTEM_CASH_ACCOUNT_NUMBER)
                .orElseGet(() -> accountRepository.save(Account.builder()
                        .accountNumber(SYSTEM_CASH_ACCOUNT_NUMBER)
                        .customerId(0L)
                        .accountType(AccountType.CURRENT)
                        .currency("INR")
                        .balance(BigDecimal.ZERO)
                        .status(AccountStatus.ACTIVE)
                        .build()));
    }
}
