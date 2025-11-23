package com.rufoof.controllers;

import com.rufoof.services.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private TextField emailField;

    @FXML
    private TextField fullNameField;

    @FXML
    private TextField contactField;

    @FXML
    private TextArea addressArea;

    @FXML
    private Button registerButton;

    @FXML
    private Button backButton;

    private AuthService authService;

    @FXML
    public void initialize() {
        authService = new AuthService();
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        // Get input values
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String email = emailField.getText().trim();
        String fullName = fullNameField.getText().trim();
        String contact = contactField.getText().trim();
        String address = addressArea.getText().trim();

        // Validation
        if (username.isEmpty() || password.isEmpty() || email.isEmpty() || fullName.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Please fill in all required fields (marked with *)");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Passwords do not match!");
            return;
        }

        if (password.length() < 6) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Password must be at least 6 characters long");
            return;
        }

        if (!email.contains("@") || !email.contains(".")) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Please enter a valid email address");
            return;
        }

        // Attempt registration (no user type needed - always REGULAR)
        boolean success = authService.register(username, password, email, fullName,
                contact, address);

        if (success) {
            showAlert(Alert.AlertType.INFORMATION, "Registration Successful",
                    "Your account has been created successfully!\n\n" +
                            "You can access both Borrower and Lender features.\n" +
                            "Please wait for admin approval before logging in.");

            // Go back to login screen
            handleBack(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Registration Failed",
                    "Username might already exist or there was an error.\n" +
                            "Please try a different username.");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) backButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.setTitle("Rufoof - Login");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load login screen");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}