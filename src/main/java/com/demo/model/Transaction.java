package com.demo.model;

import java.time.LocalDate;

public class Transaction {
    private Double amount;
    private String type; // e.g., "SEND", "RECEIVE", "CASH_OUT"
    private String description;
    private LocalDate date;

    public Transaction() {}

    public Transaction(Double amount, String type, String description) {
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.date = LocalDate.now();
    }

    public Double getAmount() {
        return amount;
    }
    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }
    public void setType(String type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }
}
