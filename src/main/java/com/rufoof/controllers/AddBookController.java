package com.rufoof.controllers;

import com.rufoof.dao.BookDAO;
import com.rufoof.models.Book;
import com.rufoof.services.AuthService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class AddBookController {

    @FXML
    private TextField isbnField;

    @FXML
    private TextField titleField;

    @FXML
    private TextField authorField;

    @FXML
    private TextField publisherField;

    @FXML
    private TextField yearField;

    @FXML
    private TextField genreField;

    @FXML
    private TextField languageField;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private ComboBox<String> conditionComboBox;

    @FXML
    private Button saveButton;

    @FXML
    private Button cancelButton;

    private BookDAO bookDAO;

    @FXML
    public void initialize() {
        bookDAO = new BookDAO();

        // Initialize condition combo box
        conditionComboBox.getItems().addAll("NEW", "GOOD", "FAIR", "POOR");
        conditionComboBox.setValue("GOOD");
    }

    @FXML
    private void handleSave(ActionEvent event) {
        // Validation
        if (titleField.getText().trim().isEmpty() || authorField.getText().trim().isEmpty()) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Title and Author are required fields!");
            return;
        }

        try {
            // Create new book
            Book newBook = new Book();
            newBook.setIsbn(isbnField.getText().trim());
            newBook.setTitle(titleField.getText().trim());
            newBook.setAuthor(authorField.getText().trim());
            newBook.setPublisher(publisherField.getText().trim());

            if (!yearField.getText().trim().isEmpty()) {
                newBook.setPublicationYear(Integer.parseInt(yearField.getText().trim()));
            }

            newBook.setGenre(genreField.getText().trim());
            newBook.setLanguage(languageField.getText().trim());
            newBook.setDescription(descriptionArea.getText().trim());
            newBook.setCondition(Book.BookCondition.valueOf(conditionComboBox.getValue()));
            newBook.setOwnerId(AuthService.getCurrentUser().getUserId());
            newBook.setStatus(Book.BookStatus.AVAILABLE);

            // Save to database
            if (bookDAO.createBook(newBook)) {
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Book added successfully!");
                closeWindow();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add book");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Validation Error",
                    "Publication year must be a valid number");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType alertType, String title, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}