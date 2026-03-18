package com.virtualbank.controllers;

import com.virtualbank.App;
import com.virtualbank.model.Child;
import com.virtualbank.repository.DataStore;
import com.virtualbank.services.AuthenticationService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.io.IOException;

public class ParentDashboardController {

    @FXML private Label welcomeLabel;
    @FXML private ListView<String> childListView;

    @FXML
    public void initialize() {
        if (!AuthenticationService.isParentLoggedIn()) {
            return;
        }
        welcomeLabel.setText("Welcome Bank Manager, " + DataStore.get().getParent().getName());
        refreshChildren();
    }

    private void refreshChildren() {
        childListView.getItems().clear();
        for (Child child : DataStore.get().getChildren()) {
            childListView.getItems().add(child.getName() + " - Balance: $" + child.getAccount().getBalance());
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
