package com.demo.controller;

import com.demo.model.ChildAccount;
import com.demo.model.ParentAccount;
import com.demo.service.AuthService;
import com.demo.model.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    private final AuthService authService = new AuthService();

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleParentLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            errorLabel.setText("Please fill in all fields");
            return;
        }

        ParentAccount account = authService.loginParent(username, password);
        if (account != null) {
            Session.setCurrentUserType("PARENT");
            Session.setCurrentUsername(username);
            navigateTo("/com/demo/fxml/mainParent.fxml");
        } else {
            errorLabel.setText("Invalid Parent credentials");
        }
    }

    @FXML
    private void handleChildLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            errorLabel.setText("Please fill in all fields");
            return;
        }

        ChildAccount account = authService.loginChild(username, password);
        if (account != null) {
            Session.setCurrentUserType("CHILD");
            Session.setCurrentUsername(username);
            navigateTo("/com/demo/fxml/mainChild.fxml");
        } else {
            errorLabel.setText("Invalid Child credentials");
        }
    }

    private void navigateTo(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
