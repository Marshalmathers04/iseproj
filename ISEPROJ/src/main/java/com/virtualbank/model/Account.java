package com.virtualbank.model;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private double balance;
    private List<SavingsGoal> savingsGoals = new ArrayList<>();
    private List<Task> tasks = new ArrayList<>();
    private List<Transaction> transactions = new ArrayList<>();

    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public List<SavingsGoal> getSavingsGoals() { return savingsGoals; }
    public void setSavingsGoals(List<SavingsGoal> savingsGoals) { this.savingsGoals = savingsGoals; }
    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }
}
