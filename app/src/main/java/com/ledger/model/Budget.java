package com.ledger.model;

import com.ledger.utils.Period;

public class Budget {
    private String budgetId;
    private String ownerId;
    private double amount;
    private Period period;

    public Budget(String budgetId, String ownerId, double amount, Period period) {
        this.budgetId = budgetId;
        this.ownerId = ownerId;
        this.amount = amount;
        this.period = period;
    }

    public double getAmount() { return amount; }
    public Period getPeriod() { return period; }
}