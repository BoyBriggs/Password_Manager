package com.lockness.ui;

import com.lockness.utils.PasswordGenerator;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class PasswordGeneratorUI extends VBox {

    public PasswordGeneratorUI() {
        // VBox settings
        setSpacing(15);
        setPadding(new Insets(20));
        setAlignment(Pos.TOP_CENTER);

        // LockNess Background Image (optional - comment out if image not available)
        try {
            Image bgImage = new Image(getClass().getResource("/images/LockNess_Team_Logo.jpg").toExternalForm());
            BackgroundSize bgSize = new BackgroundSize(1.0, 1.0, true, true, false, false);
            BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, bgSize);
            setBackground(new Background(bg));
        } catch (Exception e) {
            // If image not found, use a solid color background
            setStyle("-fx-background-color: #2c3e50;");
        }

        // Header label
        Label header = new Label("LockNess Password Generator");
        header.setFont(Font.font("Arial", 24));
        header.setTextFill(Color.WHITE);

        // Add a semi-transparent overlay
        VBox overlay = new VBox(12);
        overlay.setPadding(new Insets(15));
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.5); -fx-background-radius: 10;");
        overlay.setAlignment(Pos.CENTER);

        // UI Components
        Spinner<Integer> lengthSpinner = new Spinner<>(4, 64, 12);
        lengthSpinner.setEditable(true);

        CheckBox lowerBox = new CheckBox("Lowercase Letters");
        lowerBox.setSelected(true);
        lowerBox.setTextFill(Color.WHITE);

        CheckBox upperBox = new CheckBox("Uppercase Letters");
        upperBox.setSelected(true);
        upperBox.setTextFill(Color.WHITE);

        CheckBox digitBox = new CheckBox("Digits");
        digitBox.setSelected(true);
        digitBox.setTextFill(Color.WHITE);

        CheckBox specialBox = new CheckBox("Special Characters");
        specialBox.setSelected(true);
        specialBox.setTextFill(Color.WHITE);

        Button generateButton = new Button("Generate Password");
        generateButton.setStyle("-fx-background-color: #3b8ed0; -fx-text-fill: white;");

        TextField outputField = new TextField();
        outputField.setPromptText("Generated password will appear here");
        outputField.setEditable(false);

        // Button Event
        generateButton.setOnAction(e -> {
            try {
                int length = lengthSpinner.getValue();
                String password = PasswordGenerator.generate(
                        length,
                        lowerBox.isSelected(),
                        upperBox.isSelected(),
                        digitBox.isSelected(),
                        specialBox.isSelected()
                );
                outputField.setText(password);
            } catch (Exception ex) {
                outputField.setText("Error: " + ex.getMessage());
            }
        });

        // Add components to overlay
        overlay.getChildren().addAll(
                new Label("Password Length:") {{ setTextFill(Color.WHITE); }},
                lengthSpinner,
                lowerBox,
                upperBox,
                digitBox,
                specialBox,
                generateButton,
                outputField
        );

        // Add header and overlay to main VBox
        getChildren().addAll(header, overlay);
    }
}