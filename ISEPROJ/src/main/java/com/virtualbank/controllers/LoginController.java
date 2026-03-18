package com.virtualbank.controllers;

import com.virtualbank.App;
import com.virtualbank.model.BankData;
import com.virtualbank.model.Child;
import com.virtualbank.repository.DataStore;
import com.virtualbank.services.AuthenticationService;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;

import java.io.IOException;

public class LoginController {

    @FXML private PasswordField parentPinField;
    @FXML private ComboBox<String> childComboBox;

    @FXML
    public void initialize() {
        BankData data = DataStore.get();
        if (data.getChildren() != null) {
            for (Child child : data.getChildren()) {
                childComboBox.getItems().add(child.getName());
            }
        }
    }

    @FXML
    public void handleParentLogin() {
        try {
            AuthenticationService.loginParent(parentPinField.getText());
            App.setRoot("parent_dashboard");
        } catch (Exception e) {
            showAlert("Login Failed", "Invalid PIN.");
        }
    }

    @FXML
    public void handleChildLogin() {
        String selectedChild = childComboBox.getValue();
        if (selectedChild == null) return;
        
        BankData data = DataStore.get();
        Child child = data.getChildren().stream()
                .filter(c -> c.getName().equals(selectedChild))
                .findFirst()
                .orElse(null);
                
        if (child != null) {
            AuthenticationService.loginChild(child.getId());
            try {
                App.setRoot("child_dashboard");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
