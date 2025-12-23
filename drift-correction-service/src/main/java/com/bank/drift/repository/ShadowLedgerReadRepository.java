package com.bank.drift.repository;

import com.bank.drift.model.LedgerEntryView;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import java.util.List;

public interface ShadowLedgerReadRepository extends Repository<LedgerEntryView, Long> {

    @Query(value = """
        SELECT
          account_id,
          SUM(
            CASE
              WHEN type = 'credit' THEN amount
              ELSE -amount
            END
          ) AS balance
        FROM ledger_entries
        GROUP BY account_id
        """, nativeQuery = true)
    List<Object[]> fetchAllShadowBalances();
}
