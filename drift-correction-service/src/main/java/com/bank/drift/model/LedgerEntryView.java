package com.bank.drift.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;

@Entity
@Table(name = "ledger_entries")
public class LedgerEntryView {

    @Id
    private Long id;

    @Column(name = "account_id")
    private String accountId;

    @Column
    private String type;

    @Column
    private double amount;

    @Column(name = "event_timestamp")
    private Long eventTimestamp;

    public Long getId() {
        return id;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public Long getEventTimestamp() {
        return eventTimestamp;
    }
}
