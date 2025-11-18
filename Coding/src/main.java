package com.lockness.main;

import com.lockness.ui.PasswordGeneratorUI;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        PasswordGeneratorUI ui = new PasswordGeneratorUI();

        Scene scene = new Scene(ui, 350, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("LockNess Password Vault");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}