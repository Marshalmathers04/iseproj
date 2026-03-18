package com.virtualbank.services;

import com.virtualbank.model.Account;
import com.virtualbank.model.Child;
import com.virtualbank.model.SavingsGoal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GoalServiceTest {

    @Test
    void createGoal_addsGoalToChild() {
        Child child = new Child();
        child.setAccount(new Account());

        GoalService.createGoal(child, "Bike", 100.0);

        assertEquals(1, child.getAccount().getSavingsGoals().size());
        assertEquals("Bike", child.getAccount().getSavingsGoals().get(0).getName());
        assertEquals(0.0, child.getAccount().getSavingsGoals().get(0).getCurrentAmount());
    }

    @Test
    void addMoneyToGoal_deductsFromBalanceAndFundsGoal() {
        Child child = new Child();
        Account account = new Account();
        account.setBalance(50.0);
        child.setAccount(account);

        SavingsGoal goal = new SavingsGoal();
        goal.setName("Bike");
        goal.setTargetAmount(100.0);
        goal.setCurrentAmount(0.0);
        child.getAccount().getSavingsGoals().add(goal);

        GoalService.addMoneyToGoal(child, goal, 20.0);

        assertEquals(20.0, goal.getCurrentAmount());
        assertEquals(30.0, child.getAccount().getBalance());
        assertEquals(1, child.getAccount().getTransactions().size());
    }

    @Test
    void addMoneyToGoal_capsAtTargetAmount() {
        Child child = new Child();
        Account account = new Account();
        account.setBalance(150.0);
        child.setAccount(account);

        SavingsGoal goal = new SavingsGoal();
        goal.setName("Bike");
        goal.setTargetAmount(100.0);
        goal.setCurrentAmount(90.0);
        child.getAccount().getSavingsGoals().add(goal);

        GoalService.addMoneyToGoal(child, goal, 20.0);

        assertEquals(100.0, goal.getCurrentAmount());
        assertEquals(140.0, child.getAccount().getBalance());
    }
}
