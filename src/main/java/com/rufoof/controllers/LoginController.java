package com.rufoof.controllers;

import com.rufoof.models.User;
import com.rufoof.services.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Button registerButton;

    private AuthService authService;

    @FXML
    public void initialize() {
        authService = new AuthService();
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Please enter both username and password");
            return;
        }

        // Attempt login
        User user = authService.login(username, password);

        if (user != null) {
            showAlert(Alert.AlertType.INFORMATION, "Login Successful",
                    "Welcome back, " + user.getFullName() + "!");

            // Navigate based on user type
            if (user.getUserType() == User.UserType.ADMIN) {
                navigateToAdminDashboard();
            } else {
                navigateToDashboardSelection();
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed",
                    "Invalid username or password, or account not active.\n" +
                            "Please check your credentials or contact admin.");
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) {
        try {
            // Load registration screen
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/register.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) registerButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.setTitle("Rufoof - Register");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load registration screen");
        }
    }

    private void navigateToAdminDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/admin_dashboard.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1100, 700));
            stage.setTitle("Rufoof - Admin Dashboard");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load admin dashboard");
        }
    }

    private void navigateToDashboardSelection() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard_selection.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 800, 600));
            stage.setTitle("Rufoof - Select Dashboard");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load dashboard selection");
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