package com.rufoof.controllers;

import com.rufoof.dao.UserDAO;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleDoubleProperty;
import com.rufoof.models.User;
import com.rufoof.services.AuthService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class AdminDashboardController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private TableView<User> usersTable;

    @FXML
    private TableColumn<User, Integer> userIdColumn;

    @FXML
    private TableColumn<User, String> usernameColumn;

    @FXML
    private TableColumn<User, String> fullNameColumn;

    @FXML
    private TableColumn<User, String> emailColumn;

    @FXML
    private TableColumn<User, String> userTypeColumn;

    @FXML
    private TableColumn<User, String> statusColumn;

    @FXML
    private TableColumn<User, Double> ratingColumn;

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> filterStatusComboBox;

    @FXML
    private ComboBox<String> filterTypeComboBox;

    @FXML
    private Button approveButton;

    @FXML
    private Button rejectButton;

    @FXML
    private Button suspendButton;

    @FXML
    private Button activateButton;

    @FXML
    private Button removeButton;

    @FXML
    private Button refreshButton;

    @FXML
    private Button logoutButton;

    private UserDAO userDAO;
    private ObservableList<User> usersList;

    @FXML
    public void initialize() {
        userDAO = new UserDAO();

        // Set welcome message
        User currentUser = AuthService.getCurrentUser();
        if (currentUser != null) {
            welcomeLabel.setText("Welcome, " + currentUser.getFullName() + " (Admin)");
        }

        // Initialize table columns with explicit cell value factories
        userIdColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getUserId()).asObject());

        usernameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUsername()));

        fullNameColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFullName()));

        emailColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));

        userTypeColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUserType().name()));

        statusColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().name()));

        ratingColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleDoubleProperty(cellData.getValue().getRating()).asObject());

        // Initialize filter combo boxes
        filterStatusComboBox.setItems(FXCollections.observableArrayList(
                "All", "PENDING", "ACTIVE", "SUSPENDED", "BANNED"
        ));
        filterStatusComboBox.setValue("All");

        filterTypeComboBox.setItems(FXCollections.observableArrayList(
                "All", "REGULAR", "ADMIN"
        ));
        filterTypeComboBox.setValue("All");

        // Load users
        loadUsers();

        // Add listeners
        filterStatusComboBox.setOnAction(e -> applyFilters());
        filterTypeComboBox.setOnAction(e -> applyFilters());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }
    private void loadUsers() {
        List<User> users = userDAO.getAllUsers();
        usersList = FXCollections.observableArrayList(users);
        usersTable.setItems(usersList);
    }

    private void applyFilters() {
        List<User> allUsers = userDAO.getAllUsers();
        ObservableList<User> filteredList = FXCollections.observableArrayList();

        String statusFilter = filterStatusComboBox.getValue();
        String typeFilter = filterTypeComboBox.getValue();
        String searchText = searchField.getText().toLowerCase();

        for (User user : allUsers) {
            // Status filter
            if (!statusFilter.equals("All") && !user.getStatus().name().equals(statusFilter)) {
                continue;
            }

            // Type filter
            if (!typeFilter.equals("All") && !user.getUserType().name().equals(typeFilter)) {
                continue;
            }

            // Search filter
            if (!searchText.isEmpty()) {
                boolean matches = user.getUsername().toLowerCase().contains(searchText) ||
                        user.getFullName().toLowerCase().contains(searchText) ||
                        user.getEmail().toLowerCase().contains(searchText);
                if (!matches) {
                    continue;
                }
            }

            filteredList.add(user);
        }

        usersTable.setItems(filteredList);
    }

    @FXML
    private void handleApprove(ActionEvent event) {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to approve");
            return;
        }

        if (selectedUser.getStatus() != User.UserStatus.PENDING) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "Only pending users can be approved");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Approve User");
        confirmation.setHeaderText("Approve user: " + selectedUser.getUsername());
        confirmation.setContentText("Are you sure you want to approve this user?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (userDAO.updateUserStatus(selectedUser.getUserId(), User.UserStatus.ACTIVE)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "User approved successfully!");
                loadUsers();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to approve user");
            }
        }
    }

    @FXML
    private void handleReject(ActionEvent event) {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to reject");
            return;
        }

        if (selectedUser.getStatus() != User.UserStatus.PENDING) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "Only pending users can be rejected");
            return;
        }

        TextInputDialog reasonDialog = new TextInputDialog();
        reasonDialog.setTitle("Reject User");
        reasonDialog.setHeaderText("Reject user: " + selectedUser.getUsername());
        reasonDialog.setContentText("Please enter rejection reason:");

        Optional<String> reasonResult = reasonDialog.showAndWait();
        if (reasonResult.isPresent() && !reasonResult.get().isEmpty()) {
            if (userDAO.deleteUser(selectedUser.getUserId())) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "User rejected and removed from system.\nReason: " + reasonResult.get());
                loadUsers();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to reject user");
            }
        }
    }

    @FXML
    private void handleSuspend(ActionEvent event) {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to suspend");
            return;
        }

        if (selectedUser.getStatus() != User.UserStatus.ACTIVE) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "Only active users can be suspended");
            return;
        }

        if (selectedUser.getUserType() == User.UserType.ADMIN) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "Cannot suspend admin users");
            return;
        }

        TextInputDialog reasonDialog = new TextInputDialog();
        reasonDialog.setTitle("Suspend User");
        reasonDialog.setHeaderText("Suspend user: " + selectedUser.getUsername());
        reasonDialog.setContentText("Please enter suspension reason:");

        Optional<String> reasonResult = reasonDialog.showAndWait();
        if (reasonResult.isPresent() && !reasonResult.get().isEmpty()) {
            if (userDAO.updateUserStatus(selectedUser.getUserId(), User.UserStatus.SUSPENDED)) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "User suspended successfully.\nReason: " + reasonResult.get());
                loadUsers();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to suspend user");
            }
        }
    }

    @FXML
    private void handleActivate(ActionEvent event) {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to activate");
            return;
        }

        if (selectedUser.getStatus() == User.UserStatus.ACTIVE) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "User is already active");
            return;
        }

        if (selectedUser.getStatus() == User.UserStatus.BANNED) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "Banned users cannot be activated. Remove ban first.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Activate User");
        confirmation.setHeaderText("Activate user: " + selectedUser.getUsername());
        confirmation.setContentText("Are you sure you want to activate this user?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (userDAO.updateUserStatus(selectedUser.getUserId(), User.UserStatus.ACTIVE)) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "User activated successfully!");
                loadUsers();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to activate user");
            }
        }
    }

    @FXML
    private void handleRemove(ActionEvent event) {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to remove");
            return;
        }

        if (selectedUser.getUserType() == User.UserType.ADMIN) {
            showAlert(Alert.AlertType.WARNING, "Invalid Action", "Cannot remove admin users");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Remove User");
        confirmation.setHeaderText("Remove user: " + selectedUser.getUsername());
        confirmation.setContentText("Are you sure you want to permanently remove this user?\nThis action cannot be undone!");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Ask for reason
            TextInputDialog reasonDialog = new TextInputDialog();
            reasonDialog.setTitle("Remove User");
            reasonDialog.setHeaderText("Removal Reason");
            reasonDialog.setContentText("Please enter removal reason:");

            Optional<String> reasonResult = reasonDialog.showAndWait();
            if (reasonResult.isPresent() && !reasonResult.get().isEmpty()) {
                if (userDAO.deleteUser(selectedUser.getUserId())) {
                    showAlert(Alert.AlertType.INFORMATION, "Success",
                            "User removed successfully.\nReason: " + reasonResult.get());
                    loadUsers();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove user");
                }
            }
        }
    }

    @FXML
    private void handleRefresh(ActionEvent event) {
        loadUsers();

        // Debug: Print all users to console
        System.out.println("=== DEBUG: All Users in Database ===");
        List<User> allUsers = userDAO.getAllUsers();
        for (User u : allUsers) {
            System.out.println("ID: " + u.getUserId() +
                    ", Username: " + u.getUsername() +
                    ", Full Name: " + u.getFullName() +
                    ", Email: " + u.getEmail() +
                    ", Status: " + u.getStatus() +
                    ", Type: " + u.getUserType());
        }
        System.out.println("Total users: " + allUsers.size());

        // Debug: Print what's in the table
        System.out.println("=== DEBUG: Users in Table ===");
        ObservableList<User> tableUsers = usersTable.getItems();
        System.out.println("Table has " + tableUsers.size() + " items");
        for (User u : tableUsers) {
            System.out.println("Table row - ID: " + u.getUserId() +
                    ", Username: " + u.getUsername() +
                    ", Full Name: " + u.getFullName());
        }
        System.out.println("===================================");

        showAlert(Alert.AlertType.INFORMATION, "Refreshed",
                "User list refreshed. Total users: " + allUsers.size() +
                        "\nCheck console for details.");
    }

    @FXML
    private void handleViewDetails(ActionEvent event) {
        User selectedUser = usersTable.getSelectionModel().getSelectedItem();
        if (selectedUser == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a user to view details");
            return;
        }

        String details = String.format(
                "User Details\n\n" +
                        "User ID: %d\n" +
                        "Username: %s\n" +
                        "Full Name: %s\n" +
                        "Email: %s\n" +
                        "Contact: %s\n" +
                        "Address: %s\n" +
                        "User Type: %s\n" +
                        "Status: %s\n" +
                        "Rating: %.2f\n" +
                        "Registration Date: %s\n" +
                        "Last Login: %s",
                selectedUser.getUserId(),
                selectedUser.getUsername(),
                selectedUser.getFullName(),
                selectedUser.getEmail(),
                selectedUser.getContactInfo() != null ? selectedUser.getContactInfo() : "N/A",
                selectedUser.getAddress() != null ? selectedUser.getAddress() : "N/A",
                selectedUser.getUserType(),
                selectedUser.getStatus(),
                selectedUser.getRating(),
                selectedUser.getRegistrationDate() != null ? selectedUser.getRegistrationDate().toString() : "N/A",
                selectedUser.getLastLogin() != null ? selectedUser.getLastLogin().toString() : "Never"
        );

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("User Details");
        alert.setHeaderText("Details for: " + selectedUser.getUsername());
        alert.setContentText(details);
        alert.showAndWait();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Logout");
        confirmation.setHeaderText("Confirm Logout");
        confirmation.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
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
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}