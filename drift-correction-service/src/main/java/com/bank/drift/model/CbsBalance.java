package com.bank.drift.model;

public class CbsBalance {

    private String accountId;
    private double reportedBalance;

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public double getReportedBalance() {
        return reportedBalance;
    }

    public void setReportedBalance(double reportedBalance) {
        this.reportedBalance = reportedBalance;
    }
}
