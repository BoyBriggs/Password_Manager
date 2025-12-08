package com.lockness.main;

import com.lockness.ui.PasswordGeneratorUI;
import com.lockness.ui.AddNewUnPw;
import com.lockness.ui.ViewPasswordsUI;
import com.lockness.ui.ImportPasswordsUI;
import com.lockness.auth.UserManager;
import com.lockness.auth.User;
import com.lockness.model.PasswordVault;
import com.lockness.model.PasswordEntry;
import com.lockness.storage.JsonStorageManager;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.File;
import java.io.InputStream;
import java.util.List;


public class Main extends Application {

    private UserManager userManager = new UserManager();
    private User currentUser;

    private static final String BACKGROUND_ALL = "-fx-background-color: #0d1117;";
    private static final String DARK_THEME = "-fx-background-color: #0d1117;";
    private static final String BUTTON_STYLE = "-fx-font-size: 14px; -fx-background-color: #238636; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 20;";
    private static final String SECONDARY_BUTTON_STYLE = "-fx-font-size: 14px; -fx-background-color: #21262d; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 20;";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) {
        stage.setTitle("LockNess Password Vault");
        showWelcomeScreen(stage);
        stage.show();
    }

    //Welcome Screen is first screen that shows up when code runs
    //Only shows lockness logo and "Start button"
    private void showWelcomeScreen(Stage stage) {
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.setPrefSize(900, 500);

        // Load the image from resources
        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));

        // Create the Start button
        Button startBtn = new Button("Start");
        startBtn.setStyle("-fx-font-size: 18px; -fx-background-color: #238636; " +
                "-fx-text-fill: white; -fx-background-radius: 8; -fx-padding: 12 40;");
        startBtn.setOnAction(e -> showLoginScene(stage));

        layout.getChildren().add(startBtn);

        Scene scene = new Scene(layout, 800, 800);
        stage.setScene(scene);
        stage.show();
    }


    //Login screen appears after user selects start
    //Login screen includes login "username" and "password"
    //Login screen shows "create account" option
    private void showLoginScene(Stage stage) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label headerLabel = new Label("Welcome Back");
        headerLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle("-fx-pref-width: 300px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-pref-width: 300px;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        errorLabel.setVisible(false);

        Button loginButton = new Button("Login");
        loginButton.setStyle(BUTTON_STYLE);

        Button createButton = new Button("Create Account");
        createButton.setStyle(SECONDARY_BUTTON_STYLE);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));

        //Button backButton = new Button("Back");
        //createButton.setStyle(SECONDARY_BUTTON_STYLE);

        layout.getChildren().addAll(
                headerLabel,
                new Label("Username:") {{ setStyle("-fx-text-fill: white;"); }},
                usernameField,
                new Label("Password:") {{ setStyle("-fx-text-fill: white;"); }},
                passwordField,
                errorLabel,
                loginButton,
                createButton

        );

        loginButton.setOnAction(e -> {
            String userName = usernameField.getText();
            String password = passwordField.getText();

            boolean success = userManager.login(userName, password);

            if (success) {
                currentUser = userManager.getCurrentUser();

                // Get vault and set encryption key
                PasswordVault vault = PasswordVault.getVault(currentUser.getUsername());
                vault.setEncryptionKey(currentUser.getEncryptionKey());

                // Load saved passwords from file
                JsonStorageManager.loadVaultFromJson(
                        currentUser.getUsername(),
                        vault,
                        currentUser.getEncryptionKey()
                );

                showHomeScene(stage);
            } else {
                errorLabel.setText("⚠ Invalid username or password");
                errorLabel.setVisible(true);
            }
        });

        createButton.setOnAction(e -> showCreateScene(stage));
        stage.setScene(new Scene(layout, 500, 450));
    }

    private void showPasswordEditorScene(Stage stage) {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label headerLabel = new Label("Password Editor");
        headerLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button updatePasswordButton = new Button("✏️ Update a Password");
        updatePasswordButton.setStyle(BUTTON_STYLE);

        Button deletePasswordButton = new Button("🗑️ Delete a Password");
        deletePasswordButton.setStyle(BUTTON_STYLE);

        Button backButton = new Button("Back");
        backButton.setStyle(SECONDARY_BUTTON_STYLE);

        updatePasswordButton.setOnAction(e -> showUpdatePasswordScene(stage));
        deletePasswordButton.setOnAction(e -> showDeletePasswordScene(stage));
        backButton.setOnAction(e -> showHomeScene(stage));

        layout.getChildren().addAll(headerLabel, updatePasswordButton,
                deletePasswordButton, backButton);

        Scene scene = new Scene(layout, 500, 400);
        stage.setScene(scene);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    private void showAddPasswordScene(Stage stage) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(20));
        layout.setStyle(BACKGROUND_ALL);

        Label headerLabel = new Label("Add New Password");
        headerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        TextField websiteField = new TextField();
        websiteField.setPromptText("Website/Service");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username/Email");

        TextField passwordField = new TextField();
        passwordField.setPromptText("Password");

        Button saveButton = new Button("Save Password");
        Button backButton = new Button("Back");

        saveButton.setOnAction(e -> {
            String website = websiteField.getText();
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (website.isEmpty() || username.isEmpty() || password.isEmpty()) {
                showAlert("Error", "All fields are required");
                return;
            }

            PasswordVault vault = PasswordVault.getVault(currentUser.getUsername());
            vault.addPassword(website, username, password);

            showAlert("Success", "Password saved successfully!");
            showHomeScene(stage);
        });

        backButton.setOnAction(e -> showHomeScene(stage));

        layout.getChildren().addAll(headerLabel,
                new Label("Website/Service:"), websiteField,
                new Label("Username:"), usernameField,
                new Label("Password:"), passwordField,
                saveButton, backButton);

        Scene scene = new Scene(layout, 400, 400);
        stage.setScene(scene);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    private void showUpdatePasswordScene(Stage stage) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label headerLabel = new Label("Update Password");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        PasswordVault vault = PasswordVault.getVault(currentUser.getUsername());
        List<PasswordEntry> passwords = vault.getAllPasswords();

        if (passwords.isEmpty()) {
            Label emptyLabel = new Label("No passwords stored yet!");
            emptyLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");
            Button backButton = new Button("Back");
            backButton.setStyle(SECONDARY_BUTTON_STYLE);
            backButton.setOnAction(e -> showPasswordEditorScene(stage));
            layout.getChildren().addAll(headerLabel, emptyLabel, backButton);
            stage.setScene(new Scene(layout, 500, 350));
            return;
        }

        Label choiceLabel = new Label("Choose a Password to Update:");
        choiceLabel.setStyle("-fx-text-fill: white;");

        ChoiceBox<PasswordEntry> dropDown = new ChoiceBox<>();
        dropDown.getItems().addAll(passwords);
        dropDown.setStyle("-fx-pref-width: 300px;");

        TextField inputPassword = new TextField();
        inputPassword.setPromptText("Input Updated Password");
        inputPassword.setStyle("-fx-pref-width: 300px;");

        Button updateButton = new Button("Update");
        updateButton.setStyle(BUTTON_STYLE);

        Button backButton = new Button("Back");
        backButton.setStyle(SECONDARY_BUTTON_STYLE);

        Label successLabel = new Label("✓ Update Successful!");
        successLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px;");
        successLabel.setVisible(false);

        updateButton.setOnAction(e -> {
            PasswordEntry selected = dropDown.getValue();
            String newPassword = inputPassword.getText();

            if (selected == null || newPassword.isEmpty()) {
                successLabel.setText("⚠ Please select a password and enter a new password");
                successLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 14px;");
                successLabel.setVisible(true);
                return;
            }

            vault.updatePassword(selected.getId(), newPassword);
            successLabel.setText("✓ Update Successful!");
            successLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px;");
            successLabel.setVisible(true);
            inputPassword.clear();
        });

        backButton.setOnAction(e -> showPasswordEditorScene(stage));

        layout.getChildren().addAll(headerLabel, choiceLabel, dropDown,
                new Label("New Password:") {{ setStyle("-fx-text-fill: white;"); }},
                inputPassword, updateButton, successLabel, backButton);

        Scene scene = new Scene(layout, 450, 450);
        stage.setScene(scene);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    private void showDeletePasswordScene(Stage stage) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label headerLabel = new Label("Delete Password");
        headerLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        PasswordVault vault = PasswordVault.getVault(currentUser.getUsername());
        List<PasswordEntry> passwords = vault.getAllPasswords();

        if (passwords.isEmpty()) {
            Label emptyLabel = new Label("No passwords to delete!");
            emptyLabel.setStyle("-fx-text-fill: #8b949e; -fx-font-size: 14px;");
            Button backButton = new Button("Back");
            backButton.setStyle(SECONDARY_BUTTON_STYLE);
            backButton.setOnAction(e -> showPasswordEditorScene(stage));
            layout.getChildren().addAll(headerLabel, emptyLabel, backButton);
            stage.setScene(new Scene(layout, 500, 350));
            return;
        }

        Label choiceLabel = new Label("Choose a Password to Delete:");
        choiceLabel.setStyle("-fx-text-fill: white;");

        ChoiceBox<PasswordEntry> dropDown = new ChoiceBox<>();
        dropDown.getItems().addAll(passwords);
        dropDown.setStyle("-fx-pref-width: 300px;");

        Button deleteButton = new Button("Delete");
        deleteButton.setStyle("-fx-font-size: 14px; -fx-background-color: #da3633; -fx-text-fill: white; -fx-background-radius: 6; -fx-padding: 10 20;");

        Button backButton = new Button("Back");
        backButton.setStyle(SECONDARY_BUTTON_STYLE);

        Label successLabel = new Label("✓ Deletion Successful!");
        successLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px;");
        successLabel.setVisible(false);

        deleteButton.setOnAction(e -> {
            PasswordEntry selected = dropDown.getValue();

            if (selected == null) {
                successLabel.setText("⚠ Please select a password to delete");
                successLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 14px;");
                successLabel.setVisible(true);
                return;
            }

            vault.deletePassword(selected.getId());
            dropDown.getItems().remove(selected);
            successLabel.setText("✓ Deletion Successful!");
            successLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 14px;");
            successLabel.setVisible(true);

            if (dropDown.getItems().isEmpty()) {
                choiceLabel.setText("No more passwords to delete");
                deleteButton.setDisable(true);
            }
        });

        backButton.setOnAction(e -> showPasswordEditorScene(stage));

        layout.getChildren().addAll(headerLabel, choiceLabel, dropDown,
                deleteButton, successLabel, backButton);

        Scene scene = new Scene(layout, 500, 400);
        stage.setScene(scene);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    private void showHomeScene(Stage stage) {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label welcomeLabel = new Label("Welcome, " + currentUser.getUsername() + "!");
        welcomeLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        PasswordVault vault = PasswordVault.getVault(currentUser.getUsername());
        Label statsLabel = new Label("Passwords stored: " + vault.getPasswordCount());
        statsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #8b949e;");

        Button passwordGenButton = new Button("🔐 Password Generator");
        passwordGenButton.setStyle(BUTTON_STYLE);

        Button addPasswordButton = new Button("➕ Add Password");
        addPasswordButton.setStyle(BUTTON_STYLE);

        Button viewPasswordsButton = new Button("👁 View Passwords");
        viewPasswordsButton.setStyle(BUTTON_STYLE);

        Button passwordEditorButton = new Button("✏️ Password Editor");
        passwordEditorButton.setStyle(BUTTON_STYLE);

        Button importButton = new Button("📥 Import Passwords");
        importButton.setStyle(SECONDARY_BUTTON_STYLE);

        Button saveVaultButton = new Button("💾 Save Vault");
        saveVaultButton.setStyle(BUTTON_STYLE);

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle(SECONDARY_BUTTON_STYLE);

        // Open Password Generator
        passwordGenButton.setOnAction(e -> showPasswordGeneratorScene(stage));

        // Add new password with the new UI
        addPasswordButton.setOnAction(e -> {
            AddNewUnPw addScreen = new AddNewUnPw(stage, currentUser.getUsername(),
                    () -> showHomeScene(stage));
            addScreen.show();
        });

        // View stored passwords
        viewPasswordsButton.setOnAction(e -> {
            ViewPasswordsUI viewScreen = new ViewPasswordsUI(stage, currentUser.getUsername(),
                    () -> showHomeScene(stage));
            viewScreen.show();
        });

        // Open Password Editor
        passwordEditorButton.setOnAction(e -> showPasswordEditorScene(stage));

        // Import passwords from JSON
        importButton.setOnAction(e -> {
            ImportPasswordsUI importScreen = new ImportPasswordsUI(stage, currentUser.getUsername(),
                    () -> showHomeScene(stage));
            importScreen.show();
        });

        // Save vault to file
        saveVaultButton.setOnAction(e -> {
            boolean success = JsonStorageManager.saveVaultToJson(
                    currentUser.getUsername(),
                    vault,
                    currentUser.getEncryptionKey()
            );

            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Save Success");
                alert.setHeaderText(null);
                alert.setContentText("✓ Vault saved successfully!");
                alert.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Save Error");
                alert.setHeaderText(null);
                alert.setContentText("⚠ Failed to save vault");
                alert.showAndWait();
            }
        });

        // Logout
        logoutButton.setOnAction(e -> {
            // Save vault before logout
            JsonStorageManager.saveVaultToJson(
                    currentUser.getUsername(),
                    vault,
                    currentUser.getEncryptionKey()
            );

            // Clear encryption key from vault
            vault.clear();

            userManager.logout();
            currentUser = null;
            showWelcomeScreen(stage);
        });

        layout.getChildren().addAll(welcomeLabel, statsLabel, passwordGenButton,
                addPasswordButton, viewPasswordsButton,
                passwordEditorButton, importButton,
                saveVaultButton, logoutButton);

        Scene scene = new Scene(layout, 650, 650);
        stage.setScene(scene);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    private void showPasswordGeneratorScene(Stage stage) {
        PasswordGeneratorUI passwordGenUI = new PasswordGeneratorUI();

        // Add a back button to the password generator
        Button backButton = new Button("Back to Home");
        backButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white;");
        backButton.setOnAction(e -> showHomeScene(stage));

        passwordGenUI.getChildren().add(backButton);

        Scene scene = new Scene(passwordGenUI, 400, 500);
        stage.setScene(scene);

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    private void showCreateScene(Stage stage) {
        VBox layout = new VBox(15);
        layout.setPadding(new Insets(40));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle(DARK_THEME);

        Label headerLabel = new Label("Create Account");
        headerLabel.setStyle("-fx-font-size: 24px; -fx-text-fill: white; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");
        usernameField.setStyle("-fx-pref-width: 300px;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setStyle("-fx-pref-width: 300px;");

        Label statusLabel = new Label();
        statusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
        statusLabel.setVisible(false);

        Button createAccountButton = new Button("Create Account");
        createAccountButton.setStyle(BUTTON_STYLE);

        Button backButton = new Button("Back to Login");
        backButton.setStyle(SECONDARY_BUTTON_STYLE);

        layout.getChildren().addAll(
                headerLabel,
                new Label("Username:") {{ setStyle("-fx-text-fill: white;"); }},
                usernameField,
                new Label("Password:") {{ setStyle("-fx-text-fill: white;"); }},
                passwordField,
                statusLabel,
                createAccountButton,
                backButton
        );

        // Handler for Create Account
        createAccountButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                statusLabel.setText("⚠ Username and password cannot be empty");
                statusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                statusLabel.setVisible(true);
                return;
            }

            if (UserManager.registerUser(username, password)) {
                statusLabel.setText("✓ Account created successfully!");
                statusLabel.setStyle("-fx-text-fill: #3fb950; -fx-font-size: 12px;");
                statusLabel.setVisible(true);

                // Delay then go to login
                javafx.application.Platform.runLater(() -> {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ex) {}
                    showLoginScene(stage);
                });
            } else {
                statusLabel.setText("⚠ Username already exists");
                statusLabel.setStyle("-fx-text-fill: #f85149; -fx-font-size: 12px;");
                statusLabel.setVisible(true);
            }
        });

        backButton.setOnAction(e -> showLoginScene(stage));

        stage.setScene(new Scene(layout, 450, 450));

        Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
        BackgroundSize bgSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
        layout.setBackground(new Background(bg));
    }

    /**
     * Utility to show an error or info alert
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}