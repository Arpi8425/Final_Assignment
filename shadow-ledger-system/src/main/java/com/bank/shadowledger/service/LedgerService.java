package com.bank.shadowledger.service;

import com.bank.shadowledger.model.LedgerEntry;
import com.bank.shadowledger.model.TransactionEvent;
import com.bank.shadowledger.repository.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LedgerService {

    private final LedgerRepository repository;

    public LedgerService(LedgerRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void applyEvent(TransactionEvent event) {

        // 1️⃣ Deduplication
        if (repository.existsByEventId(event.getEventId())) {
            return; // idempotent behaviour
        }

        // 2️⃣ Negative balance prevention
        double currentBalance = getCurrentBalance(event.getAccountId());

        double delta = event.getType().equalsIgnoreCase("credit")
                ? event.getAmount()
                : -event.getAmount();

        if (currentBalance + delta < 0) {
            throw new IllegalStateException("Negative balance not allowed");
        }

        // 3️⃣ Insert immutable ledger entry
        LedgerEntry entry = new LedgerEntry();
        entry.setEventId(event.getEventId());
        entry.setAccountId(event.getAccountId());
        entry.setType(event.getType().toLowerCase());
        entry.setAmount(event.getAmount());
        entry.setEventTimestamp(event.getTimestamp());

        repository.save(entry);
    }

    public double getCurrentBalance(String accountId) {

        List<Object[]> result = repository.findLatestBalance(accountId);

        if (result.isEmpty()) {
            return 0.0;
        }

        return ((Number) result.get(0)[1]).doubleValue();
    }
}
