package com.lockness.ui;

import com.lockness.model.PasswordEntry;
import com.lockness.model.PasswordVault;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * UI for viewing and copying stored passwords
 * Shows encrypted passwords with option to reveal/copy
 */
public class ViewPasswordsUI {

    private final Stage stage;
    private final String currentUsername;
    private final Runnable onBackCallback;

    private static final String DARK_THEME = "-fx-background-color: #0d1117;";
    private static final String BUTTON_STYLE = "-fx-font-size: 14px; -fx-background-color: #238636; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 20;";
    private static final String SECONDARY_BUTTON_STYLE = "-fx-font-size: 14px; -fx-background-color: #21262d; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 8 15;";

    public ViewPasswordsUI(Stage stage, String currentUsername, Runnable onBackCallback) {
        this.stage = stage;
        this.currentUsername = currentUsername;
        this.onBackCallback = onBackCallback;
    }

    public void show() {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setStyle(DARK_THEME);

        Label title = new Label("View Passwords");
        title.setStyle("-fx-font-size: 22px; -fx-text-fill: white; -fx-font-weight: bold;");

        PasswordVault vault = PasswordVault.getVault(currentUsername);
        List<PasswordEntry> passwords = vault.getAllPasswords();

        if (passwords.isEmpty()) {
            Label emptyLabel = new Label("No passwords stored yet!");
            emptyLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");

            Button backButton = new Button("Back");
            backButton.setStyle(SECONDARY_BUTTON_STYLE);
            backButton.setOnAction(e -> onBackCallback.run());

            layout.getChildren().addAll(title, emptyLabel, backButton);
        } else {
            ScrollPane scrollPane = new ScrollPane();
            scrollPane.setStyle("-fx-background: #0d1117; -fx-background-color: #0d1117;");
            scrollPane.setFitToWidth(true);

            VBox passwordList = new VBox(10);
            passwordList.setPadding(new Insets(10));

            for (PasswordEntry entry : passwords) {
                VBox entryBox = createPasswordEntryBox(entry, vault);
                passwordList.getChildren().add(entryBox);
            }

            scrollPane.setContent(passwordList);

            Button backButton = new Button("Back");
            backButton.setStyle(SECONDARY_BUTTON_STYLE);
            backButton.setOnAction(e -> onBackCallback.run());

            layout.getChildren().addAll(title, scrollPane, backButton);
        }

        stage.setScene(new Scene(layout, 600, 500));
    }

    private VBox createPasswordEntryBox(PasswordEntry entry, PasswordVault vault) {
        VBox box = new VBox(8);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: #161b22; -fx-background-radius: 8; -fx-border-color: #30363d; -fx-border-radius: 8;");

        // Website/Service name
        Label serviceLabel = new Label(entry.getWebsite());
        serviceLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");

        // Username
        Label usernameLabel = new Label("Username: " + entry.getUsername());
        usernameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #8b949e;");

        // Password field (hidden by default)
        TextField passwordField = new TextField();
        passwordField.setEditable(false);
        passwordField.setText("••••••••••••");
        passwordField.setStyle("-fx-pref-width: 300px; -fx-background-color: #0d1117; -fx-text-fill: white;");

        // Buttons
        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER_LEFT);

        Button showButton = new Button("👁 Show");
        showButton.setStyle(SECONDARY_BUTTON_STYLE);

        Button copyButton = new Button("📋 Copy");
        copyButton.setStyle(BUTTON_STYLE);

        final boolean[] isShowing = {false};

        showButton.setOnAction(e -> {
            if (!isShowing[0]) {
                // Decrypt and show password
                String decrypted = vault.getDecryptedPassword(entry.getId());
                passwordField.setText(decrypted);
                showButton.setText("🙈 Hide");
                isShowing[0] = true;
            } else {
                // Hide password
                passwordField.setText("••••••••••••");
                showButton.setText("👁 Show");
                isShowing[0] = false;
            }
        });

        copyButton.setOnAction(e -> {
            // Decrypt and copy to clipboard
            String decrypted = vault.getDecryptedPassword(entry.getId());

            javafx.scene.input.Clipboard clipboard = javafx.scene.input.Clipboard.getSystemClipboard();
            javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
            content.putString(decrypted);
            clipboard.setContent(content);

            // Visual feedback
            copyButton.setText("✓ Copied!");
            javafx.application.Platform.runLater(() -> {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException ex) {}
                copyButton.setText("📋 Copy");
            });
        });

        buttonBox.getChildren().addAll(showButton, copyButton);

        // Created date
        Label dateLabel = new Label("Created: " + entry.getCreatedDate().toLocalDate());
        dateLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #8b949e;");

        box.getChildren().addAll(serviceLabel, usernameLabel, passwordField, buttonBox, dateLabel);

        return box;
    }
}