package com.bankflow.corebanking.ledger.service;

import com.bankflow.corebanking.account.repository.AccountRepository;
import com.bankflow.corebanking.exception.BadRequestException;
import com.bankflow.corebanking.exception.ResourceNotFoundException;
import com.bankflow.corebanking.ledger.entity.EntryType;
import com.bankflow.corebanking.ledger.entity.LedgerEntry;
import com.bankflow.corebanking.ledger.repository.LedgerRepository;
import com.bankflow.corebanking.transfer.entity.Transfer;
import com.bankflow.corebanking.transfer.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

@Service
@Validated
public class LedgerServiceImpl implements LedgerService {

    private final LedgerRepository ledgerRepository;
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public LedgerServiceImpl(
            LedgerRepository ledgerRepository,
            AccountRepository accountRepository,
            TransferRepository transferRepository
    ) {
        this.ledgerRepository = ledgerRepository;
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    @Override
    @Transactional
    public void recordTransfer(Long transferId, Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new BadRequestException("Debit and credit accounts must be different");
        }

        LedgerEntry debit = LedgerEntry.builder()
                .transferId(transferId)
                .accountId(fromAccountId)
                .entryType(EntryType.DEBIT)
                .amount(amount)
                .build();

        LedgerEntry credit = LedgerEntry.builder()
                .transferId(transferId)
                .accountId(toAccountId)
                .entryType(EntryType.CREDIT)
                .amount(amount)
                .build();

        ledgerRepository.saveAll(List.of(debit, credit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntry> getEntriesByAccount(Long accountId, Long customerId) {
        requireAccountOwnership(accountId, customerId);
        return ledgerRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntry> getEntriesByTransfer(Long transferId, Long customerId) {
        Transfer transfer = transferRepository.findById(transferId)
                .orElseThrow(() -> new ResourceNotFoundException("Transfer not found"));

        boolean ownsFrom = accountRepository.findByIdAndCustomerId(transfer.getFromAccountId(), customerId).isPresent();
        boolean ownsTo = accountRepository.findByIdAndCustomerId(transfer.getToAccountId(), customerId).isPresent();
        if (!ownsFrom && !ownsTo) {
            throw new ResourceNotFoundException("Transfer not found");
        }
        return ledgerRepository.findByTransferId(transferId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateBalance(Long accountId, Long customerId) {
        requireAccountOwnership(accountId, customerId);
        return ledgerRepository.calculateBalance(accountId);
    }

    private void requireAccountOwnership(Long accountId, Long customerId) {
        accountRepository.findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
    }
}
