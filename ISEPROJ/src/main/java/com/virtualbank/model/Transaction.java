package com.virtualbank.model;

import com.virtualbank.enums.TransactionType;
import java.time.LocalDate;

public class Transaction {
    private String id;
    private double amount;
    private TransactionType type;
    private LocalDate date;
    private String description;

    public Transaction() {} // For Jackson

    public Transaction(String id, double amount, TransactionType type, LocalDate date, String description) {
        this.id = id;
        this.amount = amount;
        this.type = type;
        this.date = date;
        this.description = description;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
