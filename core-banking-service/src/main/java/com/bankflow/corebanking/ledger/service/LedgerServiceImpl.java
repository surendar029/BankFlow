package com.bankflow.corebanking.ledger.service;

import com.bankflow.corebanking.exception.BadRequestException;
import com.bankflow.corebanking.ledger.entity.EntryType;
import com.bankflow.corebanking.ledger.entity.LedgerEntry;
import com.bankflow.corebanking.ledger.repository.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.util.List;

@Service
@Validated
public class LedgerServiceImpl implements LedgerService {

    private final LedgerRepository ledgerRepository;

    public LedgerServiceImpl(LedgerRepository ledgerRepository) {
        this.ledgerRepository = ledgerRepository;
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
    public List<LedgerEntry> getEntriesByAccount(Long accountId) {
        return ledgerRepository.findByAccountIdOrderByCreatedAtDesc(accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LedgerEntry> getEntriesByTransfer(Long transferId) {
        return ledgerRepository.findByTransferId(transferId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateBalance(Long accountId) {
        return ledgerRepository.calculateBalance(accountId);
    }
}
