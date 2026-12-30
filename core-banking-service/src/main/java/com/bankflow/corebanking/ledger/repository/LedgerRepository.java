package com.bankflow.corebanking.ledger.repository;

import com.bankflow.corebanking.ledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    List<LedgerEntry> findByTransferId(Long transferId);

    @Query("""
            SELECT COALESCE(SUM(
                CASE WHEN e.entryType = com.bankflow.corebanking.ledger.entity.EntryType.CREDIT
                     THEN e.amount
                     ELSE -e.amount
                END
            ), 0)
            FROM LedgerEntry e
            WHERE e.accountId = :accountId
            """)
    BigDecimal calculateBalance(@Param("accountId") Long accountId);
}
