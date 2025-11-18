import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.w3c.dom.Text;

public class Main extends Application {

    private UserManager userManager = new UserManager();
    private User currentUser;

    private static final String BACKGROUND_ALL = "-fx-background-color: cyan;";

    public static void main(String[] args) { launch(args); }

    @Override
    public void start(Stage stage) {
        stage.setTitle("LockNess Password Manager");
        showLoginScene(stage);
        stage.show();
    }

    private void showLoginScene(Stage stage) {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setStyle(BACKGROUND_ALL);

        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();

        Button loginButton = new Button("Login");
        Button createButton = new Button("Create Account");

        layout.getChildren().addAll(
                new Label("Username: "), usernameField,
                new Label("Password: "), passwordField,
                loginButton, createButton
        );

        loginButton.setOnAction(e -> {
            String userName = usernameField.getText();
            String password = passwordField.getText();

            boolean success = userManager.login(userName, password);

            if (success) {
                currentUser = userManager.getCurrentUser();
                showHomeScene(stage);
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid username or password.");
                alert.show();
            }
        });

        createButton.setOnAction(e-> showCreateScene(stage));
        stage.setScene(new Scene(layout, 400, 300));
    }


    // PLACEHOLDER REMOVE WHEN COMPLETE
    private void showHomeScene(Stage stage) {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getChildren().add(new Label("Welcome, " + currentUser.getUsername() + "!"));

        Button logoutButton = new Button("Logout");
        layout.getChildren().add(logoutButton);

        logoutButton.setOnAction(e -> {
            userManager.logout();
            currentUser = null;
            showLoginScene(stage);
        });

        Scene scene = new Scene(layout, 400, 300);
        stage.setScene(scene);
    }

    private void showCreateScene(Stage stage) {
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));
        layout.setStyle(BACKGROUND_ALL);

        TextField usernameField = new TextField();
        PasswordField passwordField = new PasswordField();

        Button createAccountButton = new Button("Create Account");
        layout.getChildren().addAll(
                new Label("Username: "), usernameField,
                new Label("Password: "), passwordField,
                createAccountButton
        );

        createAccountButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                showAlert("Invalid Input", "Username and password cannot be empty");
                return;
            }

            if (userManager.registerUser(username, password)) {
                // Automatically log in
                currentUser = userManager.getUser(username);

                Alert alert = new Alert(Alert.AlertType.INFORMATION,
                        "Account created successfully! You are now logged in.");
                alert.showAndWait();

                showHomeScene(stage); // Go to dashboard immediately
            } else {
                showAlert("Registration Failure", "User credentials already in use");
            }
        });

        stage.setScene(new Scene(layout, 400, 300));
    }


    /**
     * DO NOT REMOVE THIS IT WILL BREAK THE GUI
     * Utility to show an error or info alert
     * @param title
     * @param message
     */
    private void showAlert(String title, String message){
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

}