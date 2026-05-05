package com.demo;

import com.demo.model.ChildAccount;
import com.demo.service.AuthService;
import com.demo.service.RepoService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Launcher extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader;
        RepoService repo = new RepoService();
        if(repo.getData().isEmpty()){
            fxmlLoader = new FXMLLoader(getClass().getResource("fxml/Register.fxml"));
        }else{
            fxmlLoader = new FXMLLoader(getClass().getResource("fxml/Login.fxml"));
        }
        Scene scene = new Scene(fxmlLoader.load());
        stage.setTitle("REGIcSc3*6TER!");
        stage.setScene(scene);
        stage.show();
    }

    /*public static void main(String[]  args){
        AuthService auth = new AuthService();
        RepoService repo = new RepoService();

        auth.registerParent("nigga","pass");
        repo.addChild("yoooonigger","asd");
        repo.addChild("yoooonigge","asd");
        ChildAccount child = auth.loginChild("yooonigge","asd");
        System.out.println(child);
    }*/

}
