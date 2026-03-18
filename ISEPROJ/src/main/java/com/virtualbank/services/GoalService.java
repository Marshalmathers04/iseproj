package com.virtualbank.services;

import com.virtualbank.model.Child;
import com.virtualbank.model.SavingsGoal;
import com.virtualbank.repository.DataStore;

import java.util.UUID;

public class GoalService {

    public static void createGoal(Child child, String name, double targetAmount) {
        if (targetAmount <= 0) {
            throw new IllegalArgumentException("Target amount must be positive");
        }
        SavingsGoal goal = new SavingsGoal();
        goal.setId(UUID.randomUUID().toString());
        goal.setName(name);
        goal.setTargetAmount(targetAmount);
        goal.setCurrentAmount(0);

        child.getAccount().getSavingsGoals().add(goal);
        DataStore.saveData();
    }

    public static void addMoneyToGoal(Child child, SavingsGoal goal, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (goal.getCurrentAmount() + amount > goal.getTargetAmount()) {
            amount = goal.getTargetAmount() - goal.getCurrentAmount();
        }
        
        AccountService.withdraw(child, amount, "Funded Savings Goal: " + goal.getName());
        
        goal.setCurrentAmount(goal.getCurrentAmount() + amount);
        DataStore.saveData();
    }
}
