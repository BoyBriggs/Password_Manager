package com.lockness.ui;

import com.lockness.model.PasswordVault;
import com.lockness.storage.JsonStorageManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

/**
 * UI for importing passwords from plain JSON files
 */
public class ImportPasswordsUI {

    private final Stage stage;
    private final String currentUsername;
    private final Runnable onBackCallback;

    private static final String DARK_THEME = "-fx-background-color: #0d1117;";
    private static final String BUTTON_STYLE = "-fx-font-size: 14px; -fx-background-color: #238636; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 20;";
    private static final String SECONDARY_BUTTON_STYLE = "-fx-font-size: 14px; -fx-background-color: #21262d; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 20;";

    public ImportPasswordsUI(Stage stage, String currentUsername, Runnable onBackCallback) {
        this.stage = stage;
        this.currentUsername = currentUsername;
        this.onBackCallback = onBackCallback;
    }

    public void show() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label title = new Label("Import Passwords");
        title.setStyle("-fx-font-size: 22px; -fx-text-fill: white; -fx-font-weight: bold;");

        Label infoLabel = new Label(
                "Import passwords from a JSON file.\n\n" +
                        "Expected format:\n" +
                        "[\n" +
                        "  {\"website\": \"example.com\", \"password\": \"pass123\"},\n" +
                        "  ...\n" +
                        "]"
        );
        infoLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 12px;");
        infoLabel.setWrapText(true);
        infoLabel.setMaxWidth(400);

        TextField filePathField = new TextField();
        filePathField.setPromptText("Select JSON file...");
        filePathField.setEditable(false);
        filePathField.setStyle("-fx-pref-width: 400px;");

        Button browseButton = new Button("Browse...");
        browseButton.setStyle(SECONDARY_BUTTON_STYLE);

        Button importButton = new Button("Import");
        importButton.setStyle(BUTTON_STYLE);
        importButton.setDisable(true);

        Button backButton = new Button("Back");
        backButton.setStyle(SECONDARY_BUTTON_STYLE);

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");
        statusLabel.setVisible(false);

        final File[] selectedFile = {null};

        browseButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Select JSON File");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("JSON Files", "*.json")
            );

            File file = fileChooser.showOpenDialog(stage);
            if (file != null) {
                selectedFile[0] = file;
                filePathField.setText(file.getAbsolutePath());
                importButton.setDisable(false);
            }
        });

        importButton.setOnAction(e -> {
            if (selectedFile[0] != null) {
                PasswordVault vault = PasswordVault.getVault(currentUsername);

                int imported = JsonStorageManager.importFromPlainJson(
                        selectedFile[0].getAbsolutePath(),
                        vault
                );

                if (imported > 0) {
                    statusLabel.setText("✓ Successfully imported " + imported + " passwords!");
                    statusLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px;");
                    statusLabel.setVisible(true);

                    // Note: Vault will be saved on logout
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Import Complete");
                    alert.setHeaderText(null);
                    alert.setContentText("Imported " + imported + " passwords.\nDon't forget to save your vault!");
                    alert.showAndWait();
                } else {
                    statusLabel.setText("⚠ Failed to import passwords. Check file format.");
                    statusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 14px;");
                    statusLabel.setVisible(true);
                }
            }
        });

        backButton.setOnAction(e -> {
            if (onBackCallback != null) {
                onBackCallback.run();
            }
        });

        layout.getChildren().addAll(
                title,
                infoLabel,
                new Label("Select File:") {{ setStyle("-fx-text-fill: white;"); }},
                filePathField,
                browseButton,
                importButton,
                statusLabel,
                backButton
        );

        stage.setScene(new Scene(layout, 550, 500));
    }
}