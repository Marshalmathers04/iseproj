package com.virtualbank;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        if (com.virtualbank.repository.DataStore.get().getParent() == null) {
            com.virtualbank.model.Parent p = new com.virtualbank.model.Parent();
            p.setName("Mom");
            p.setPinHash(com.virtualbank.services.AuthenticationService.hashPin("1234"));
            com.virtualbank.repository.DataStore.get().setParent(p);

            com.virtualbank.model.Child c = new com.virtualbank.model.Child();
            c.setId(java.util.UUID.randomUUID().toString());
            c.setName("Alex");
            c.setAccount(new com.virtualbank.model.Account());
            com.virtualbank.repository.DataStore.get().getChildren().add(c);

            com.virtualbank.services.AccountService.deposit(c, 25.50, "Initial Deposit");
            com.virtualbank.services.TaskService.createTask(c, "Clean Room", 5.0);
            com.virtualbank.services.GoalService.createGoal(c, "New Video Game", 60.0);
        }

        scene = new Scene(loadFXML("login"), 800, 600);
        scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        stage.setTitle("Virtual Bank for Kids");
        stage.setScene(scene);
        stage.show();
    }

    public static void setRoot(String fxml) throws IOException {
        scene.setRoot(loadFXML(fxml));
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource(fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        launch();
    }
}
