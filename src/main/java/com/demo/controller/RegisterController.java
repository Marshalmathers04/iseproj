package com.demo.controller;

import com.demo.service.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    private final AuthService authService = new AuthService();
    @FXML
    private TextField name;

    @FXML
    private PasswordField password;

    @FXML
    private Button parentToggler;



    @FXML
    private void handleRegister() {
        String nameF = name.getText();
        String passwordF = password.getText();

        if (nameF == null || nameF.trim().isEmpty() || passwordF == null || passwordF.trim().isEmpty()) {
            return;
        }

        FXMLLoader loader;
        if (authService.registerParent(nameF,passwordF)){
            loader = new FXMLLoader(
                    getClass().getResource("/com/demo/fxml/mainParent.fxml")
            );

        }else{
            loader = new FXMLLoader(
                    getClass().getResource("/com/demo/fxml/Login.fxml")
            );
        }

        try {

            Parent root = loader.load();

            Stage stage = (Stage) name.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }


    }
}