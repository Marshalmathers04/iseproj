package com.virtualbank.controllers;

import com.virtualbank.App;
import com.virtualbank.model.Child;
import com.virtualbank.model.Task;
import com.virtualbank.model.SavingsGoal;
import com.virtualbank.services.AuthenticationService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;

public class ChildDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Label balanceLabel;
    @FXML private ListView<String> taskListView;
    @FXML private ListView<String> goalListView;

    @FXML
    public void initialize() {
        Child currentChild = AuthenticationService.getLoggedInChild();
        if (currentChild == null) {
            return;
        }
        
        welcomeLabel.setText("Welcome to your Vault, " + currentChild.getName() + "!");
        balanceLabel.setText(String.format("$%.2f", currentChild.getAccount().getBalance()));

        for (Task task : currentChild.getAccount().getTasks()) {
            taskListView.getItems().add(task.getDescription() + " - $" + task.getReward() + " [" + task.getStatus() + "]");
        }

        for (SavingsGoal goal : currentChild.getAccount().getSavingsGoals()) {
            goalListView.getItems().add(goal.getName() + " - Saved: $" + goal.getCurrentAmount() + " / $" + goal.getTargetAmount());
        }
    }

    @FXML
    public void handleLogout() {
        AuthenticationService.logout();
        try {
            App.setRoot("login");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
