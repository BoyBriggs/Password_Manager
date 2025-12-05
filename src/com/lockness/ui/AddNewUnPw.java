package com.lockness.ui;

import com.lockness.model.PasswordVault;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AddNewUnPw {

    private final Stage stage;
    private final String currentUsername;
    private final Runnable onBackCallback;

    public AddNewUnPw(Stage stage, String currentUsername, Runnable onBackCallback) {
        this.stage = stage;
        this.currentUsername = currentUsername;
        this.onBackCallback = onBackCallback;
    }

    public void show() {

        Label title = new Label("Add New Username / Password");
        title.setStyle("-fx-font-size: 22px; -fx-text-fill: white;");

        TextField serviceField = new TextField();
        serviceField.setPromptText("Service Name (ex: Gmail)");
        serviceField.setStyle("-fx-pref-width: 300px;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle("-fx-pref-width: 300px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-pref-width: 300px;");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #58a6ff; -fx-font-size: 14px;");
        statusLabel.setVisible(false);

        Button saveBtn = new Button("Save");
        saveBtn.setStyle("-fx-font-size: 16px; -fx-background-color: #238636; -fx-text-fill: white; -fx-background-radius: 6;");

        Button backBtn = new Button("Back");
        backBtn.setStyle("-fx-font-size: 14px; -fx-background-color: #21262d; -fx-text-fill: white; -fx-background-radius: 6;");

        saveBtn.setOnAction(e -> {
            String service = serviceField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (service.isEmpty() || username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("⚠ All fields required!");
                statusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 14px;");
                statusLabel.setVisible(true);
                return;
            }

            // Save to the vault
            PasswordVault vault = PasswordVault.getVault(currentUsername);
            vault.addPassword(service, username, password);

            statusLabel.setText("✓ Saved successfully!");
            statusLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px;");
            statusLabel.setVisible(true);

            // Clear fields
            serviceField.clear();
            usernameField.clear();
            passwordField.clear();

            System.out.println("Password saved for user: " + currentUsername);
            System.out.println("Service: " + service);
            System.out.println("Username: " + username);
        });

        backBtn.setOnAction(e -> {
            if (onBackCallback != null) {
                onBackCallback.run();
            }
        });

        VBox layout = new VBox(15, title, serviceField, usernameField, passwordField,
                statusLabel, saveBtn, backBtn);
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: #0d1117; -fx-padding: 20;");
        layout.setPrefSize(500, 450);

        stage.setScene(new Scene(layout));
    }
}