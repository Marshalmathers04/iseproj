package com.virtualbank.services;

import com.virtualbank.model.Account;
import com.virtualbank.model.Child;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    @Test
    void deposit_addsAmountToBalance() {
        Child child = new Child();
        Account account = new Account();
        account.setBalance(10.0);
        child.setAccount(account);

        AccountService.deposit(child, 5.0, "Allowance");

        assertEquals(15.0, child.getAccount().getBalance());
        assertEquals(1, child.getAccount().getTransactions().size());
    }

    @Test
    void withdraw_subtractsAmountFromBalance() {
        Child child = new Child();
        Account account = new Account();
        account.setBalance(10.0);
        child.setAccount(account);

        AccountService.withdraw(child, 5.0, "Bought candy");

        assertEquals(5.0, child.getAccount().getBalance());
        assertEquals(1, child.getAccount().getTransactions().size());
    }

    @Test
    void withdraw_throwsException_whenInsufficientFunds() {
        Child child = new Child();
        Account account = new Account();
        account.setBalance(10.0);
        child.setAccount(account);

        assertThrows(IllegalArgumentException.class, () -> {
            AccountService.withdraw(child, 15.0, "Too expensive");
        });
    }
}
