package com.virtualbank.services;

import com.virtualbank.enums.TransactionType;
import com.virtualbank.model.Account;
import com.virtualbank.model.Child;
import com.virtualbank.model.Transaction;
import com.virtualbank.repository.DataStore;

import java.time.LocalDate;
import java.util.UUID;

public class AccountService {

    public static void deposit(Child child, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }
        Account account = child.getAccount();
        account.setBalance(account.getBalance() + amount);
        
        Transaction tx = new Transaction(
            UUID.randomUUID().toString(),
            amount,
            TransactionType.DEPOSIT,
            LocalDate.now(),
            description
        );
        account.getTransactions().add(tx);
        DataStore.saveData();
    }

    public static void withdraw(Child child, double amount, String description) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }
        Account account = child.getAccount();
        if (account.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        account.setBalance(account.getBalance() - amount);

        Transaction tx = new Transaction(
            UUID.randomUUID().toString(),
            amount,
            TransactionType.WITHDRAWAL,
            LocalDate.now(),
            description
        );
        account.getTransactions().add(tx);
        DataStore.saveData();
    }
}
