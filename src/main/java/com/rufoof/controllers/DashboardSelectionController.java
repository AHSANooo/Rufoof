package com.rufoof.controllers;

import com.rufoof.services.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class DashboardSelectionController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Button borrowerDashboardButton;

    @FXML
    private Button lenderDashboardButton;

    @FXML
    private Button logoutButton;

    @FXML
    public void initialize() {
        var currentUser = AuthService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName() + "!");
        }
    }

    @FXML
    private void handleBorrowerDashboard(ActionEvent event) {
        navigateToDashboard("/fxml/borrower_dashboard.fxml", "Rufoof - Borrower Dashboard");
    }

    @FXML
    private void handleLenderDashboard(ActionEvent event) {
        navigateToDashboard("/fxml/lender_dashboard.fxml", "Rufoof - Lender Dashboard");
    }

    private void navigateToDashboard(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();

            Stage stage = (Stage) borrowerDashboardButton.getScene().getWindow();
            Scene scene = new Scene(root, 1100, 700);
            stage.setScene(scene);
            stage.setTitle(title);

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not load dashboard");
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        AuthService authService = new AuthService();
        authService.logout();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1024, 768));
            stage.setTitle("Rufoof - Login");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not return to login screen");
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