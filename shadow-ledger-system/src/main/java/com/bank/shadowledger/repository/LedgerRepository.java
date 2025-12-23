package com.bank.shadowledger.repository;

import com.bank.shadowledger.model.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LedgerRepository extends JpaRepository<LedgerEntry, Long> {

    boolean existsByEventId(String eventId);

    @Query(value = """
        SELECT
          event_id,
          SUM(
            CASE
              WHEN type = 'credit' THEN amount
              ELSE -amount
            END
          ) OVER (
            PARTITION BY account_id
            ORDER BY event_timestamp, event_id
          ) AS balance
        FROM ledger_entries
        WHERE account_id = :accountId
        ORDER BY event_timestamp DESC, event_id DESC
        LIMIT 1
        """, nativeQuery = true)
    List<Object[]> findLatestBalance(@Param("accountId") String accountId);
}
